package pe.edu.vallegrande.sparkcore.pipeline;


import pe.edu.vallegrande.contracts.PipelineStage;

public interface PipelineStep {

    PipelineStage stage();

    String description();

    StepResult execute(PipelineContext context) throws Exception;
}

