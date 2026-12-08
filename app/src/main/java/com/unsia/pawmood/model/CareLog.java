package com.unsia.pawmood.model;

import java.io.Serializable;

/**
 * Model catatan perawatan anabul (vaksin, grooming, obat cacing, atau observasi mood).
 */
public class CareLog implements Serializable {
    private final String id;
    private final String catName;
    private final String careType;
    private final String moodObserved;
    private final String date;
    private final String time;
    private final String signsSummary;
    private final String notes;
    private final String vetPhone;
    private final boolean reminderEnabled;

    public CareLog(String id, String catName, String careType, String moodObserved,
                   String date, String time, String signsSummary, String notes,
                   String vetPhone, boolean reminderEnabled) {
        this.id = id;
        this.catName = catName;
        this.careType = careType;
        this.moodObserved = moodObserved;
        this.date = date;
        this.time = time;
        this.signsSummary = signsSummary;
        this.notes = notes;
        this.vetPhone = vetPhone;
        this.reminderEnabled = reminderEnabled;
    }

    public String getId() { return id; }
    public String getCatName() { return catName; }
    public String getCareType() { return careType; }
    public String getMoodObserved() { return moodObserved; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getSignsSummary() { return signsSummary; }
    public String getNotes() { return notes; }
    public String getVetPhone() { return vetPhone; }
    public boolean isReminderEnabled() { return reminderEnabled; }

    public String getFormattedSchedule() {
        return date + " • " + time + " WIB";
    }
}
