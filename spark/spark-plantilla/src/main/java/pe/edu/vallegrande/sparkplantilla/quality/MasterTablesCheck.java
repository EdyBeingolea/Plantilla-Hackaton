package pe.edu.vallegrande.sparkplantilla.quality;


import pe.edu.vallegrande.contracts.PlantillaSchema;
import pe.edu.vallegrande.sparkcore.layer.ValidationResult;
import pe.edu.vallegrande.sparkcore.quality.QualityCheck;
import pe.edu.vallegrande.sparkcore.quality.QualityReport;

import java.util.List;

public final class MasterTablesCheck implements QualityCheck {

    private static final List<String> MASTERS = List.of(PlantillaSchema.PLANTILLA);

    @Override
    public List<QualityReport.Check> evaluate(ValidationResult validation) {
        return MASTERS.stream().map(master -> {
            long acepted = validation.counts().get(master).accepted();
            return new QualityReport.Check("Tabla maestra " + master
                    + " con datos validos ", acepted > 0, acepted + " filas validas");
        }).toList();
    }
}
