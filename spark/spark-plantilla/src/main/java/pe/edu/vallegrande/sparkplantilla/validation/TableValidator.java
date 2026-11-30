package pe.edu.vallegrande.sparkplantilla.validation;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

public interface TableValidator {

    String table();

    Dataset<Row> check(Dataset<Row> raw, ReferenceData references);

    Dataset<Row> silver(Dataset<Row> check);

    default ReferenceData publish(Dataset<Row> check, ReferenceData reference) {
        return reference;
    }

}
