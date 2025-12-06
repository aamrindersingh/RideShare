package org.example.rideshare.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rides")
public class Ride {

    @Id
    private String id;

    private String userId;      // passenger who requested
    private String driverId;    // driver who accepted (null initially)

    private String pickupLocation;
    private String dropLocation;

    private String status;      // REQUESTED, ACCEPTED, COMPLETED

    private Date createdAt;

    // convenience constructor for new rides
    public Ride(String userId, String pickupLocation, String dropLocation) {
        this.userId = userId;
        this.pickupLocation = pickupLocation;
        this.dropLocation = dropLocation;
        this.status = "REQUESTED";
        this.createdAt = new Date();
    }
}


