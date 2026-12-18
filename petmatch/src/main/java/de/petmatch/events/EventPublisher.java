package de.petmatch.events;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class EventPublisher<T> {

    private static final System.Logger LOGGER =
            System.getLogger(EventPublisher.class.getName());

    private final List<Consumer<T>> listener =
            new CopyOnWriteArrayList<>();

    public void abonnieren(Consumer<T> neuerListener) {

        listener.add(Objects.requireNonNull(neuerListener));
    }

    public void veroeffentlichen(T event) {

        Objects.requireNonNull(event);

        for (Consumer<T> empfaenger : listener) {

            try {
                empfaenger.accept(event);
            } catch (RuntimeException e) {

                LOGGER.log(
                        System.Logger.Level.WARNING,
                        "Fehler bei der Verarbeitung eines Domain-Events."
                );
            }
        }
    }
}
