package com.formhouse.model;

public class SchoolClass {
    private final int id;
    private final String name;
    private final String stage;
    private final String levelLabel;
    private final String section;
    private final int levelOrder;
    private final Integer homeroomTeacherId;

    public SchoolClass(int id, String name, String stage, String levelLabel,
                       String section, int levelOrder, Integer homeroomTeacherId) {
        this.id = id;
        this.name = name;
        this.stage = stage;
        this.levelLabel = levelLabel;
        this.section = section;
        this.levelOrder = levelOrder;
        this.homeroomTeacherId = homeroomTeacherId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getStage() { return stage; }
    public String getLevelLabel() { return levelLabel; }
    public String getSection() { return section; }
    public int getLevelOrder() { return levelOrder; }
    public Integer getHomeroomTeacherId() { return homeroomTeacherId; }

    @Override
    public String toString() {
        return name;
    }
}
