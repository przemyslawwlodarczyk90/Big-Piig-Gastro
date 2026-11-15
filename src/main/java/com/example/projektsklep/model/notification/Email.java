package com.example.projektsklep.model.notification;

import com.example.projektsklep.model.entities.order.Observable;
import com.example.projektsklep.model.entities.order.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Email implements Observer {

    private static final Logger logger = LoggerFactory.getLogger(Email.class);

    private final Order order;
    private final StringBuilder capturedOutput = new StringBuilder();

    public Email(Order order) {
        this.order = order;
    }

    @Override
    public void update(Observable observable) {
        if (observable instanceof Order changed) {
            String message = "E-mail - zamówienie numer: " + changed.getId() + " zmieniło status na: " + changed.getOrderStatus();
            capturedOutput.append(message);
            logger.info(message);
        }
    }

    public String getCapturedOutput() {
        return capturedOutput.toString();
    }
}
