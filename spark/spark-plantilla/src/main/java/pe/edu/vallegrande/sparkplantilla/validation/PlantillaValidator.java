package pe.edu.vallegrande.sparkplantilla.validation;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import pe.edu.vallegrande.sparkcore.layer.BronzeTables;
import pe.edu.vallegrande.sparkcore.layer.ValidationResult;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PlantillaValidator {

    private final List<TableValidator> validators ;

    public PlantillaValidator(){
        this(List.of(new SaleValidator()));
    }

    public PlantillaValidator(List<TableValidator> validators){
        this.validators = List.copyOf(validators);
    }

    public ValidationResult validate(BronzeTables bronze) {
        Map<String, Dataset<Row>> checked = new LinkedHashMap<>();
        Map<String, Dataset<Row>> silver = new LinkedHashMap<>();
        ReferenceData referenceData = ReferenceData.empety();
        return null;
    }
}
