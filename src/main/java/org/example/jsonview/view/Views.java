package org.example.jsonview.view;

public final class Views {

    private Views() {
    }

    public interface UserSummary {
    }

    public interface UserDetails extends UserSummary {
    }

    public interface OrderSummary {
    }

    public interface OrderDetails extends OrderSummary {
    }
}