package pe.edu.vallegrande.sparkcore.step;



import pe.edu.vallegrande.contracts.PipelineStage;
import pe.edu.vallegrande.sparkcore.layer.GoldTables;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineContext;
import pe.edu.vallegrande.sparkcore.pipeline.PipelineStep;
import pe.edu.vallegrande.sparkcore.pipeline.StepResult;

import java.util.LinkedHashMap;
import java.util.Map;

public final class GoldStep implements PipelineStep {
    private final GoldAnalytics analytics;

    public GoldStep(GoldAnalytics analytics) {
        this.analytics = analytics;
    }

    @Override
    public PipelineStage stage() {
        return PipelineStage.GOLD;
    }

    @Override
    public String description() {
        return analytics.description();
    }

    @Override
    public StepResult execute(PipelineContext context) {
        GoldTables gold = analytics.analyze(context.validation());
        context.gold(gold);
        Map<String, Long> rowsByTable = new LinkedHashMap<>();
        gold.tables().forEach((name, table) -> rowsByTable.put(name, table.count()));
        long rows = rowsByTable.get(gold.primary());
        return StepResult.completed(rows, analytics.detail(rows), Map.of(
                "primaryTable", gold.primary(),
                "tableCount", rowsByTable.size(),
                "rowsByTable", rowsByTable,
                "summary", gold.summaryValues()));
    }
}

