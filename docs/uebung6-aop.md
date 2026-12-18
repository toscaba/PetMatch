# Übung 6: Projektweiterentwicklung und Aspect Oriented Programming (AOP)

## 1. Analyse von AOP-Anwendungsfällen

Im Rahmen der Weiterentwicklung von PetMatch wurde untersucht, an welchen Stellen aspektorientierte Programmierung (AOP) sinnvoll eingesetzt werden kann. Die Anwendung besteht bislang aus den drei Bounded Contexts Nutzerverwaltung, Tierverwaltung und Terminvermittlung. Innerhalb dieser Bereiche befinden sich verschiedene fachliche Methoden, die unabhängig voneinander ähnliche technische Anforderungen aufweisen.

Zu den identifizierten Cross-cutting Concerns zählen insbesondere Logging, Fehlerprotokollierung, Sicherheitsüberprüfungen und Performance-Messungen. Diese Funktionalitäten betreffen mehrere Bereiche der Anwendung, gehören jedoch nicht unmittelbar zur eigentlichen Domänenlogik. Eine direkte Implementierung innerhalb jeder Methode würde zu wiederholendem Code führen und die Lesbarkeit sowie Wartbarkeit beeinträchtigen.

Für die erste Integration von AOP wurde daher das Logging ausgewählt. Aufgrund der bestehenden Technologieauswahl mit Java, Maven und Javalin wurde AspectJ anstelle von Spring AOP eingesetzt. Dadurch konnte auf die Einführung eines zusätzlichen Anwendungsframeworks verzichtet werden.

Der implementierte `LoggingAspect` definiert einen gemeinsamen Pointcut für die öffentlichen Methoden der Klassen `NutzerVerwaltung`, `TierVerwaltung` und `TerminVerwaltung`. Die jeweiligen Methodenausführungen stellen dabei die Join Points dar. Mithilfe eines Before-Advice wird vor der Ausführung einer Methode deren Signatur protokolliert. Ein AfterThrowing-Advice erfasst zusätzlich auftretende Exceptions und protokolliert deren Typ. Auf die Ausgabe von Methodenparametern wurde bewusst verzichtet, um beispielsweise Passwörter oder Sitzungstoken nicht zu protokollieren.

Ein After-Advice wird nach einer Methodenausführung ausgeführt. Ein weiterer Advice-Typ ist der Around-Advice, mit dem sich beispielsweise die Ausführungsdauer einer Methode messen ließe. Dieser wurde im aktuellen Entwicklungsstand noch nicht benötigt.

Das Weaving erfolgt bereits während der Kompilierung mithilfe des in Maven eingebundenen AspectJ-Plugins. Dadurch wird die technische Funktionalität automatisch mit den ausgewählten Methoden verbunden, ohne die fachlichen Methoden einzeln erweitern zu müssen.

Die Integration wurde durch zusätzliche JUnit-Tests überprüft. Insgesamt ermöglicht AOP eine bessere Trennung zwischen fachlichen und technischen Verantwortlichkeiten. Gleichzeitig muss berücksichtigt werden, dass automatisch ausgeführte Aspekte das Nachvollziehen von Programmabläufen erschweren können. Weitere mögliche Anwendungsfälle sind zukünftig die Performance-Überwachung oder die Zentralisierung ausgewählter Sicherheitsprüfungen.

## 2. Dokumentation und Reflexion des LLM-Einsatzes

Bei der Weiterentwicklung von PetMatch wurde ein Large Language Model (LLM) zur Unterstützung der Implementierung von AOP sowie zur Erweiterung der bestehenden Geschäftsprozesse eingesetzt. Zunächst wurde mithilfe des LLM untersucht, welche wiederkehrenden technischen Funktionalitäten innerhalb der bestehenden Architektur als Cross-cutting Concerns eingeordnet werden können. Dabei wurden insbesondere Logging, Fehlerbehandlung, Sicherheitsüberprüfungen und Performance-Messungen als mögliche Anwendungsbereiche identifiziert.

Das LLM unterstützte anschließend bei der Auswahl einer geeigneten AOP-Technologie. Da PetMatch auf Javalin und Maven basiert, wurde die Integration von AspectJ gegenüber einer zusätzlichen Einführung von Spring bevorzugt. Die erforderlichen Maven-Abhängigkeiten und Plugin-Konfigurationen wurden mit Unterstützung des LLM entwickelt und anhand der lokalen Build-Ergebnisse überprüft.

Das LLM unterstützte die Definition des Pointcuts und der Advices. Fünf zusätzliche JUnit-Tests überprüften die Integration. Bei der Auswertung des JaCoCo-Reports half das LLM, die reduzierte Coverage des Aspekts durch generierten Weaving-Code einzuordnen. Beide selbst implementierten Advices waren hinsichtlich ihrer Instruktionen vollständig abgedeckt. Protokolliert wurden weder Methodenparameter noch sensible Nutzerdaten.

Darüber hinaus unterstützte das LLM die Weiterentwicklung der Domain-Events `NutzerRegistriert` und `NutzerAngemeldet` sowie die Implementierung eines `EventPublisher` und einer Nutzerstatistik. Dabei wurde erneut nach dem TDD-Prinzip gearbeitet. Ergänzend wurden die Benutzeroberflächen für die Anmeldung, Registrierung und Profilverwaltung hinsichtlich Eingabevalidierung, Benutzerführung und Fehlerbehandlung verbessert.

Eine Herausforderung bestand darin, die generierten Vorschläge mit der bestehenden Projektstruktur und den Implementierungen der anderen Teammitglieder abzugleichen. Nicht jede vorgeschlagene Erweiterung war für den aktuellen Entwicklungsstand erforderlich. Daher mussten die Vorschläge hinsichtlich ihres tatsächlichen Mehrwerts und des vorgesehenen Projektumfangs kritisch bewertet werden.

Insgesamt erwies sich das LLM insbesondere bei der Erklärung neuer Technologien, der Erstellung von Testfällen und der Interpretation von Fehlermeldungen als hilfreich. Die eigenständige Überprüfung der Ergebnisse durch Tests blieb jedoch notwendig. Für zukünftige Entwicklungen ergibt sich daraus die Erkenntnis, dass LLMs insbesondere als unterstützendes Werkzeug eingesetzt werden sollten, während Architekturentscheidungen und die fachliche Bewertung weiterhin durch das Entwicklungsteam erfolgen.

## 3. Ergebnis und Testabdeckung

Die bestehende Geschäftslogik wurde um zwei Domain-Events, eine ereignisbasierte Nutzerstatistik und einen kontextübergreifenden Logging-Aspekt erweitert. Zusätzlich wurde das Frontend der Nutzerverwaltung hinsichtlich Eingabevalidierung, Benutzerführung und Fehlerbehandlung weiterentwickelt. Die Zahl der automatisierten Tests stieg von 167 auf 191. Der abschließende lokale Maven-Build und die CI-Prüfung auf GitHub waren erfolgreich.

Die Testabdeckung wurde mit JaCoCo am Abschluss von Übung 6 ermittelt:

| Bereich | Instruction Coverage | Branch Coverage |
| --- | ---: | ---: |
| Gesamtanwendung | 64 % | 77 % |
| Nutzerverwaltung | 95 % | 88 % |
| EventPublisher | 100 % | 100 % |
| Logging-Aspekt | 68 % | 25 % |

Die geringere Abdeckung des Logging-Aspekts ist unter anderem durch generierten AspectJ-Code bedingt. Die beiden selbst implementierten Advices wurden hinsichtlich ihrer Instruktionen vollständig abgedeckt. Die HTTP-Routen in `App.java` waren noch nicht durch entsprechende Integrationstests abgedeckt.

Für die Implementierung und Überprüfung sind insbesondere folgende Dateien relevant:

- [LoggingAspect.java](../petmatch/src/main/java/de/petmatch/aspects/LoggingAspect.java)
- [LoggingAspectTest.java](../petmatch/src/test/java/de/petmatch/aspects/LoggingAspectTest.java)
- [EventPublisher.java](../petmatch/src/main/java/de/petmatch/events/EventPublisher.java)
- [NutzerVerwaltung.java](../petmatch/src/main/java/de/petmatch/nutzerverwaltung/NutzerVerwaltung.java)
- [NutzerStatistik.java](../petmatch/src/main/java/de/petmatch/nutzerverwaltung/NutzerStatistik.java)
- [pom.xml](../petmatch/pom.xml)
