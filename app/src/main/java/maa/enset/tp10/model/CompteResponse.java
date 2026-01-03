package maa.enset.tp10.model;

import com.google.gson.annotations.SerializedName;

public class CompteResponse {
    @SerializedName("_embedded")
    private EmbeddedComptes embedded;

    public EmbeddedComptes getEmbedded() {
        return embedded;
    }

    public void setEmbedded(EmbeddedComptes embedded) {
        this.embedded = embedded;
    }
}
