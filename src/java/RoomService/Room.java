package RoomService;

import com.google.gson.annotations.SerializedName;
import java.time.LocalDate;

public class Room {
    private long id;
    private String name;
    public Location location;
    public Details details;

    @SerializedName("price_per_month_gbp")
    private long pricePerMonthGbp;

    @SerializedName("availability_date")
    private LocalDate availabilityDate;

    @SerializedName("spoken_languages")
    private String[] spokenLanguages;

    public long getID() { return id; }
    public void setID(long value) { this.id = value; }

    public String getName() { return name; }
    public void setName(String value) { this.name = value; }

    public Location getLocation() { return location; }
    public void setLocation(Location value) { this.location = value; }

    public Details getDetails() { return details; }
    public void setDetails(Details value) { this.details = value; }

    public long getPricePerMonthGbp() { return pricePerMonthGbp; }
    public void setPricePerMonthGbp(long value) { this.pricePerMonthGbp = value; }

    public LocalDate getAvailabilityDate() { return availabilityDate; }
    public void setAvailabilityDate(LocalDate value) { this.availabilityDate = value; }

    public String[] getSpokenLanguages() { return spokenLanguages; }
    public void setSpokenLanguages(String[] value) { this.spokenLanguages = value; }
}




