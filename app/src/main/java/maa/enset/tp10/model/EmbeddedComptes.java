package maa.enset.tp10.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EmbeddedComptes {
    @SerializedName("comptes")
    private List<Compte> comptes;

    public List<Compte> getComptes() {
        return comptes;
    }

    public void setComptes(List<Compte> comptes) {
        this.comptes = comptes;
    }
}
