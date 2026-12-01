package pe.edu.vallegrande.sparkplantilla;

import pe.edu.vallegrande.contracts.PlantillaSchema;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineStep;
import pe.edu.vallegrande.sparkcore.quality.QualityGate;
import pe.edu.vallegrande.sparkcore.step.*;
import pe.edu.vallegrande.sparkplantilla.extracion.CsvExtractor;
import pe.edu.vallegrande.sparkplantilla.quality.MasterTablesCheck;
import pe.edu.vallegrande.sparkplantilla.step.BronzeStep;
import pe.edu.vallegrande.sparkplantilla.step.ValidationStep;
import pe.edu.vallegrande.sparkplantilla.validation.PlantillaValidator;

import java.util.List;

public final class PlantillaSteps {

    private PlantillaSteps() {
    }

    public static List<PipelineStep> medallon(GoldAnalytics analytics) {
        return List.of(
                new BronzeStep(new CsvExtractor()),
                new ValidationStep(new PlantillaValidator()),
                new QuarantineStep(),
                new SilverStep(),
                new QualityGateStep(qualityGate()),
                new GoldStep(analytics),
                new ExportStep()
        );
    }

    private static QualityGate qualityGate() {
        return new QualityGate(PlantillaSchema.RULES_VERSION, List.of(new MasterTablesCheck()));
    }

}
