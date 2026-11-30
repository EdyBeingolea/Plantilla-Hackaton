package pe.edu.vallegrande.sparkcore.step;


import pe.edu.vallegrande.sparkcore.layer.GoldTables;
import pe.edu.vallegrande.sparkcore.layer.ValidationResult;

public interface GoldAnalytics {

    String description();

    GoldTables analyze(ValidationResult silver);

    String detail(long rows);
}
