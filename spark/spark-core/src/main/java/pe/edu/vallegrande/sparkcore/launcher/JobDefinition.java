package pe.edu.vallegrande.sparkcore.launcher;

import pe.edu.vallegrande.contracts.JobType;
import pe.edu.vallegrande.sparkcore.pipeline.Pipeline;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineStep;

import java.util.List;

public interface JobDefinition {

    JobType type();

    List<PipelineStep> steps();

    default Pipeline pipeline() {
        return new Pipeline(steps());
    }
}

