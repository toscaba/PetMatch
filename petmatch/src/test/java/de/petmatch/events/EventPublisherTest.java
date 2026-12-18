package de.petmatch.events;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventPublisherTest {

    @Test
    void eventWirdAnListenerUebergeben() {

        EventPublisher<String> publisher = new EventPublisher<>();
        List<String> empfangeneEvents = new ArrayList<>();

        publisher.abonnieren(empfangeneEvents::add);

        publisher.veroeffentlichen("TestEvent");

        assertEquals(List.of("TestEvent"), empfangeneEvents);
    }

    @Test
    void mehrereListenerErhaltenDasselbeEvent() {

        EventPublisher<String> publisher = new EventPublisher<>();

        List<String> ersterEmpfaenger = new ArrayList<>();
        List<String> zweiterEmpfaenger = new ArrayList<>();

        publisher.abonnieren(ersterEmpfaenger::add);
        publisher.abonnieren(zweiterEmpfaenger::add);

        publisher.veroeffentlichen("TestEvent");

        assertEquals(List.of("TestEvent"), ersterEmpfaenger);
        assertEquals(List.of("TestEvent"), zweiterEmpfaenger);
    }

    @Test
    void eventOhneListenerKannVeroeffentlichtWerden() {

        EventPublisher<String> publisher = new EventPublisher<>();

        assertDoesNotThrow(() ->
                publisher.veroeffentlichen("TestEvent")
        );
    }

    @Test
    void fehlerhafterListenerUnterbrichtVerarbeitungNicht() {

        EventPublisher<String> publisher = new EventPublisher<>();
        List<String> empfangeneEvents = new ArrayList<>();

        publisher.abonnieren(event -> {
            throw new IllegalStateException("Testfehler");
        });

        publisher.abonnieren(empfangeneEvents::add);

        assertDoesNotThrow(() ->
                publisher.veroeffentlichen("TestEvent")
        );

        assertEquals(List.of("TestEvent"), empfangeneEvents);
    }

    @Test
    void ungueltigerListenerWirdAbgelehnt() {

        EventPublisher<String> publisher = new EventPublisher<>();

        assertThrows(NullPointerException.class, () ->
                publisher.abonnieren(null)
        );
    }

    @Test
    void ungueltigesEventWirdAbgelehnt() {

        EventPublisher<String> publisher = new EventPublisher<>();

        assertThrows(NullPointerException.class, () ->
                publisher.veroeffentlichen(null)
        );
    }
}