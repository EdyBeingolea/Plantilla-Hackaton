package pe.edu.vallegrande.jobsales;


import pe.edu.vallegrande.contracts.JobType;
import pe.edu.vallegrande.sparkcore.launcher.JobDefinition;
import pe.edu.vallegrande.sparkcore.launcher.JobLauncher;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineStep;
import pe.edu.vallegrande.jobsales.anality.SalesAnality;
import pe.edu.vallegrande.sparkcore.step.GoldAnalytics;
import pe.edu.vallegrande.sparkplantilla.PlantillaSteps;

import java.util.List;
import java.util.Objects;

public final class SalesAnioJob implements JobDefinition {

    private final GoldAnalytics goldAnalytics;

    public SalesAnioJob(){
        this(new SalesAnality());
    }

    SalesAnioJob(GoldAnalytics analytics){
        this.goldAnalytics = Objects.requireNonNull(analytics, "analytics");
    }

    public static void main(String[] args) {
        JobLauncher.launch(new SalesAnioJob(), args);
    }

    @Override
    public JobType type() {
        return JobType.PLANTILLA;
    }

    @Override
    public List<PipelineStep> steps() {
        return PlantillaSteps.medallon(goldAnalytics);
    }

}
