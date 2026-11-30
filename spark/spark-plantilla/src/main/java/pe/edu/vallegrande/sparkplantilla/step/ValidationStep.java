package pe.edu.vallegrande.sparkplantilla.step;


import pe.edu.vallegrande.contracts.PipelineStage;
import pe.edu.vallegrande.contracts.WorkerProtocol;
import pe.edu.vallegrande.sparkcore.layer.ValidationResult;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineContext;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineStep;
import pe.edu.vallegrande.sparkcore.pipeline.StepResult;
import pe.edu.vallegrande.sparkcore.publication.JsonPublisher;
import pe.edu.vallegrande.sparkplantilla.validation.PlantillaValidator;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ValidationStep implements PipelineStep {
    private final PlantillaValidator validator;

    public ValidationStep(PlantillaValidator validator) {
        this.validator = validator;
    }

    @Override
    public PipelineStage stage() {
        return PipelineStage.VALIDATION;
    }

    @Override
    public String description() {
        return "Tipos de datos, reglas de calidad, duplicados e integridad entre tablas";
    }

    @Override
    public StepResult execute(PipelineContext context) throws IOException {
        ValidationResult validation = validator.validate(context.bronze());
        context.validation(validation);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("received", validation.received());
        summary.put("accepted", validation.accepted());
        summary.put("rejected", validation.rejectedCount());
        summary.put("tables", validation.counts());
        summary.put("reasons", validation.reasons());
        JsonPublisher.write(context.output().resolve(WorkerProtocol.VALIDATION_FILE), summary);
        return StepResult.completed(validation.received(),
                validation.accepted() + " filas válidas y " + validation.rejectedCount() + " observadas", summary);
    }
}

