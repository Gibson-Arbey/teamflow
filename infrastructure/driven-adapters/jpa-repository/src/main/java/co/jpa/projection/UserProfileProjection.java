package co.jpa.projection;

import java.util.UUID;

public interface UserProfileProjection {

    UUID getUserId();

    String getUsername();

    String getImageLocation();
}
