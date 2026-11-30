package pe.edu.vallegrande.sparkcore.step;


import pe.edu.vallegrande.contracts.PipelineStage;
import pe.edu.vallegrande.contracts.WorkerProtocol;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineContext;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineStep;
import pe.edu.vallegrande.sparkcore.pipeline.StepResult;
import pe.edu.vallegrande.sparkcore.publication.JsonPublisher;
import pe.edu.vallegrande.sparkcore.quality.QualityGate;
import pe.edu.vallegrande.sparkcore.quality.QualityReport;

import java.io.IOException;

public final class QualityGateStep implements PipelineStep {
    private final QualityGate gate;

    public QualityGateStep(QualityGate gate) {
        this.gate = gate;
    }

    @Override
    public PipelineStage stage() {
        return PipelineStage.QUALITY_GATE;
    }

    @Override
    public String description() {
        return "Se comparan los rechazos de cada tabla con la tolerancia del job";
    }

    @Override
    public StepResult execute(PipelineContext context) throws IOException {
        QualityReport report = gate.evaluate(context.validation(), context.maxRejectedRatio());
        context.quality(report);
        JsonPublisher.write(context.output().resolve(WorkerProtocol.QUALITY_FILE), report);
        long rows = context.validation().received();
        var metrics = java.util.Map.<String, Object>of(
                "published", report.published(),
                "received", report.received(),
                "accepted", report.accepted(),
                "rejected", report.rejected(),
                "rejectedRatio", report.rejectedRatio(),
                "maxRejectedRatio", report.maxRejectedRatio(),
                "tables", report.tables(),
                "dimensions", report.dimensions(),
                "reasons", report.reasons(),
                "checks", report.checks());
        return report.published() ? StepResult.completed(rows, report.decision(), metrics)
                : StepResult.blocked(rows, report.decision(), metrics);
    }
}
