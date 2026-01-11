package com.medreminder;

public class Medicine {
    private int id;
    private String name;
    private String dosage;
    private String time;
    private String frequency;
    private String beforeAfterFood;
    private String instructions;
    private int userId;
    private boolean isActive;

    public Medicine() {}

    public Medicine(String name, String dosage, String time, String frequency,
                    String beforeAfterFood, String instructions, int userId) {
        this.name = name;
        this.dosage = dosage;
        this.time = time;
        this.frequency = frequency;
        this.beforeAfterFood = beforeAfterFood;
        this.instructions = instructions;
        this.userId = userId;
        this.isActive = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public String getBeforeAfterFood() { return beforeAfterFood; }
    public void setBeforeAfterFood(String beforeAfterFood) {
        this.beforeAfterFood = beforeAfterFood;
    }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}