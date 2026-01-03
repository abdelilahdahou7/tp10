package maa.enset.tp10.model;

import com.google.gson.annotations.SerializedName;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;
import java.util.Date;

@Root(name = "compte", strict = false)
public class Compte {

    @SerializedName("id")
    @Element(name = "id", required = false)
    private Long id;

    @SerializedName("solde")
    @Element(name = "solde")
    private double solde;

    @Element(name = "type")
    private String type;

    @Element(name = "currency", required = false)
    private String currency;

    @Element(name = "createdAt", required = false)
    private Date createdAt;

    public Compte() {
    }

    public Compte(Long id, double solde, String type, String currency, Date createdAt) {
        this.id = id;
        this.solde = solde;
        this.type = type;
        this.currency = currency;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
