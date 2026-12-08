package com.unsia.pawmood.model;

import java.io.Serializable;

/**
 * Model sinyal bahasa tubuh & suara kucing berdasarkan panduan International Cat Care & Cat Care Society.
 */
public class CatSignal implements Serializable {
    private final String id;
    private final String category; // "Ekor", "Telinga & Mata", "Suara & Sikap"
    private final String title;
    private final String emojiBadge;
    private final String moodLevel; // "Senang", "Penasaran", "Waspada"
    private final String shortMeaning;
    private final String detailExplanation;
    private final String ownerTips;
    private final String referenceUrl;
    private boolean favorite;

    public CatSignal(String id, String category, String title, String emojiBadge,
                     String moodLevel, String shortMeaning, String detailExplanation,
                     String ownerTips, String referenceUrl, boolean favorite) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.emojiBadge = emojiBadge;
        this.moodLevel = moodLevel;
        this.shortMeaning = shortMeaning;
        this.detailExplanation = detailExplanation;
        this.ownerTips = ownerTips;
        this.referenceUrl = referenceUrl;
        this.favorite = favorite;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getEmojiBadge() { return emojiBadge; }
    public String getMoodLevel() { return moodLevel; }
    public String getShortMeaning() { return shortMeaning; }
    public String getDetailExplanation() { return detailExplanation; }
    public String getOwnerTips() { return ownerTips; }
    public String getReferenceUrl() { return referenceUrl; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
}
