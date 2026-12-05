package com.technova.washtrack.tracking.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.technova.washtrack.laundryoperations.application.LaundryOrderService;
import com.technova.washtrack.laundryoperations.domain.model.LaundryOrder;
import com.technova.washtrack.tracking.domain.model.OrderStage;
import com.technova.washtrack.tracking.domain.model.StageChange;

/** Laundry Operations and Tracking talk only through events; ids are unique to this class. */
@SpringBootTest
class LaundryProgressPolicyTests {

    @Autowired
    private TrackingService tracking;

    @Autowired
    private NotificationService notifications;

    @Autowired
    private LaundryOrderService laundry;

    private OrderStage stageOf(long orderId) {
        return tracking.search(null).stream().filter(t -> t.orderId() == orderId).findFirst().orElseThrow().stage();
    }

    @Test
    void receivingAnOrderStartsItsTrackingAndNotifiesTheCustomer() {
        laundry.receive(7301L, "ORD-007301", 9701L, 3);

        assertEquals(OrderStage.RECEIVED, stageOf(7301L));
        assertEquals(OrderStage.RECEIVED, notifications.list(9701L, false).get(0).stage());
    }

    @Test
    void trackingFollowsTheProcessingAndRecordsEveryStageOnce() {
        LaundryOrder order = laundry.receive(7302L, "ORD-007302", 9702L, 2);

        laundry.advance(order.id());
        assertEquals(OrderStage.IN_PROCESS, stageOf(7302L));
        for (int i = 0; i < 4; i++) {
            laundry.advance(order.id());
        }

        assertEquals(OrderStage.READY_FOR_DELIVERY, stageOf(7302L));
        assertEquals(List.of(OrderStage.RECEIVED, OrderStage.IN_PROCESS, OrderStage.READY_FOR_DELIVERY),
                tracking.history(7302L).stream().map(StageChange::stage).toList());
    }

    @Test
    void anOrderAlreadyTrackedKeepsItsTracking() {
        tracking.start(7303L, "ORD-007303", 9703L);

        laundry.receive(7303L, "ORD-007303", 9703L, 1);

        assertEquals(1, tracking.history(7303L).size());
    }
}
