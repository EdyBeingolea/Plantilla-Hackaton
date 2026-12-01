package pe.edu.vallegrande.sparkcore.launcher;

import org.apache.spark.sql.SparkSession;
import pe.edu.vallegrande.contracts.WorkerProtocol;
import pe.edu.vallegrande.sparkcore.config.SparkSessionFactory;
import pe.edu.vallegrande.sparkcore.config.WorkerConfig;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineResult;
import pe.edu.vallegrande.sparkcore.publication.JsonPublisher;
import pe.edu.vallegrande.sparkcore.publication.S3RunPublisher;

import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Map;

public final class JobLauncher {

    private JobLauncher() {
    }

    public static void launch(JobDefinition job, String[] args) {
        if (args.length < 1 || args.length > 4) {
            System.err.println("Uso: " + job.type().mainClass() + " [input-directory] [output-directory] [threshold] [spark-ui-seconds]");
            System.exit(WorkerProtocol.EXIT_FAILED);
        }
        int exitCode;
        try {
            Path input = Path.of(args.length > 0 ? args[0] : "data");
            Path output = Path.of(args.length > 1 ? args[1] : "runtime/" + job.type().label());
            double threshold = args.length > 2 ? Double.parseDouble(args[2]) : 0.05;
            int uiSeconds = args.length > 3 ? Integer.parseInt(args[3]) : 0;
            Files.createDirectories(output);
            exitCode = run(job, input, output, threshold, uiSeconds, WorkerConfig.load());
        } catch (Exception error) {
            System.err.println("El job " + job.type().label() + " terminó con error: " + error.getMessage());
            error.printStackTrace();
            exitCode = WorkerProtocol.EXIT_FAILED;
        }
        System.exit(exitCode);
    }

    public static int run(JobDefinition job, Path input, Path output, double threshold, int uiSeconds, WorkerConfig config)
            throws Exception {
        S3RunPublisher s3Publisher = S3RunPublisher.fromEnvironment().orElse(null);
        SparkSession spark = null;
        try {
            spark = SparkSessionFactory.create(config.forJob(job.type().label(), output.getFileName().toString()));
            Map<String, Object> info = SparkSessionFactory.describe(spark, output);
            System.out.println(job.type().label() + " · Spark " + info.get("sparkVersion") + " en " + info.get("master")
                    + " · UI: " + info.get("uiUrl"));
            PipelineResult result = job.pipeline().run(spark, input, output, threshold);
            JsonPublisher.write(output.resolve(WorkerProtocol.RESULT_FILE), result);
            if (s3Publisher != null) {
                System.out.println("Artefactos publicados en " + s3Publisher.publish(job.type(), input, output, result));
            }
            System.out.println("Resultado: " + (result.published() ? "PUBLICADO" : "BLOQUEADO POR CALIDAD")
                    + " · recibidas " + result.received() + " · válidas " + result.accepted() + " · rechazadas " + result.rejected());
            keepUiAlive(info, uiSeconds);
            return result.published() ? WorkerProtocol.EXIT_SUCCEEDED : WorkerProtocol.EXIT_QUALITY_FAILED;
        } finally {
            if (spark != null) spark.stop();
            if (s3Publisher != null) s3Publisher.close();
        }
    }

    private static void keepUiAlive(Map<String, Object> info, int seconds) throws InterruptedException {
        if (seconds <= 0 || info.get("uiUrl") == null) {
            return;
        }
        System.out.println("Spark UI disponible en " + info.get("uiUrl") + " durante " + seconds + " segundos");
        Thread.sleep(seconds * 1000L);
    }
}
