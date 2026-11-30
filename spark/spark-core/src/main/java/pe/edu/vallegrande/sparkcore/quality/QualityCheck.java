package pe.edu.vallegrande.sparkcore.quality;

import pe.edu.vallegrande.sparkcore.layer.ValidationResult;

import java.util.List;

public interface QualityCheck {

    List<QualityReport.Check> evaluate(ValidationResult validation);
}
