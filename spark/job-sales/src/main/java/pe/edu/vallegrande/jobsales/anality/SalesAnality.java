package pe.edu.vallegrande.jobsales.anality;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import pe.edu.vallegrande.contracts.PlantillaSchema;
import pe.edu.vallegrande.sparkcore.layer.GoldTables;
import pe.edu.vallegrande.sparkcore.layer.ValidationResult;
import pe.edu.vallegrande.sparkcore.step.GoldAnalytics;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.apache.spark.sql.functions.*;

public final class SalesAnality implements GoldAnalytics {
    public static final String BY_YEAR = "ventas_por_anio";
    public static final String BY_CATEGORY = "ventas_por_categoria";

    @Override
    public String description() {
        return "Limpieza de transacciones y resumen de ingresos por año y categoría";
    }

    @Override
    public GoldTables analyze(ValidationResult silver) {
        Dataset<Row> cleaned = clean(silver.silver(PlantillaSchema.PLANTILLA)).cache();
        Map<String, Dataset<Row>> tables = new LinkedHashMap<>();
        tables.put(BY_YEAR, byYear(cleaned));
        tables.put(BY_CATEGORY, byCategory(cleaned));
        return new GoldTables(BY_YEAR, tables, summary(cleaned));
    }

    @Override
    public String detail(long rows) {
        return rows + " años con ventas procesadas";
    }

    private Dataset<Row> clean(Dataset<Row> source) {
        if (source == null) {
            throw new IllegalStateException("La tabla Silver '" + PlantillaSchema.PLANTILLA + "' no está disponible");
        }

        Dataset<Row> cleaned = source
                .withColumn("Date", coalesce(
                        to_date(col("Date"), "M/d/yy"),
                        to_date(col("Date"), "yyyy-MM-dd")))
                .withColumn("Year", coalesce(
                        expr("try_cast(trim(`Year`) AS INT)"),
                        year(col("Date"))))
                .withColumn("Product Category", trim(col("Product Category")))
                .withColumn("Sub Category", trim(col("Sub Category")))
                .withColumn("Quantity", expr("try_cast(regexp_replace(trim(`Quantity`), '[,$]', '') AS INT)"))
                .withColumn("Unit Cost", money("Unit Cost"))
                .withColumn("Unit Price", money("Unit Price"))
                .withColumn("Cost", money("Cost"))
                .withColumn("Revenue", money("Revenue"))
                .withColumn("Cost", coalesce(col("Cost"), col("Quantity").multiply(col("Unit Cost"))))
                .withColumn("Revenue", coalesce(col("Revenue"), col("Quantity").multiply(col("Unit Price"))))
                .withColumn("Profitability", col("Revenue").minus(col("Cost")));

        return cleaned.filter(col("Year").isNotNull()
                .and(col("Product Category").isNotNull())
                .and(length(col("Product Category")).gt(0))
                .and(col("Quantity").gt(0))
                .and(col("Unit Cost").geq(0))
                .and(col("Unit Price").geq(0))
                .and(col("Cost").geq(0))
                .and(col("Revenue").geq(0)));
    }

    private static org.apache.spark.sql.Column money(String column) {
        return expr("try_cast(regexp_replace(trim(`" + column + "`), '[,$]', '') AS DECIMAL(18, 2))");
    }

    private Dataset<Row> byYear(Dataset<Row> cleaned) {
        return cleaned.groupBy("Year")
                .agg(count(lit(1)).alias("transacciones"),
                        sum("Quantity").alias("unidades_vendidas"),
                        round(sum("Revenue"), 2).alias("ingresos"),
                        round(sum("Cost"), 2).alias("costos"),
                        round(sum("Profitability"), 2).alias("ganancia"))
                .orderBy(col("Year"));
    }

    private Dataset<Row> byCategory(Dataset<Row> cleaned) {
        return cleaned.groupBy("Product Category")
                .agg(count(lit(1)).alias("transacciones"),
                        sum("Quantity").alias("unidades_vendidas"),
                        round(sum("Revenue"), 2).alias("ingresos"),
                        round(sum("Profitability"), 2).alias("ganancia"))
                .orderBy(col("ingresos").desc());
    }

    private Dataset<Row> summary(Dataset<Row> cleaned) {
        return cleaned.agg(count(lit(1)).alias("transacciones_limpias"),
                countDistinct("Year").alias("anios"),
                sum("Quantity").alias("unidades_vendidas"),
                round(sum("Revenue"), 2).alias("ingresos_totales"),
                round(sum("Cost"), 2).alias("costos_totales"),
                round(sum("Profitability"), 2).alias("ganancia_total"));
    }
}
