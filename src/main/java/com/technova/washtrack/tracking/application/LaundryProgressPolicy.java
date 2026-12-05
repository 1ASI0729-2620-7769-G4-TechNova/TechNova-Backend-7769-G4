package com.technova.washtrack.tracking.application;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.technova.washtrack.laundryoperations.domain.event.LaundryOrderReceived;
import com.technova.washtrack.laundryoperations.domain.event.LaundryOrderStageAdvanced;
import com.technova.washtrack.laundryoperations.domain.model.LaundryStatus;
import com.technova.washtrack.tracking.domain.model.OrderStage;

/**
 * Policy "the order's tracking follows its processing at the laundry". It runs in the same request as the
 * laundry step, so the customer's tracking does not depend on the browser staying open.
 */
@Component
class LaundryProgressPolicy {

    private final TrackingService tracking;

    LaundryProgressPolicy(TrackingService tracking) {
        this.tracking = tracking;
    }

    @EventListener
    void onLaundryOrderReceived(LaundryOrderReceived event) {
        tracking.startIfNotTracked(event.orderId(), event.orderNumber(), event.customerId());
    }

    @EventListener
    void onLaundryOrderStageAdvanced(LaundryOrderStageAdvanced event) {
        tracking.moveForwardTo(event.orderId(), event.status() == LaundryStatus.READY_FOR_DELIVERY
                ? OrderStage.READY_FOR_DELIVERY : OrderStage.IN_PROCESS);
    }
}
