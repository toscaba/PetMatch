package de.petmatch.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.AfterThrowing;

import java.util.logging.Logger;

@Aspect
public class LoggingAspect {

    private static final Logger LOGGER =
            Logger.getLogger(LoggingAspect.class.getName());

    @Pointcut(
            "execution(public * de.petmatch.nutzerverwaltung.NutzerVerwaltung.*(..))"
            + " || execution(public * de.petmatch.tierverwaltung.TierVerwaltung.*(..))"
            + " || execution(public * de.petmatch.terminvermittlung.TerminVerwaltung.*(..))"
    )
    public void verwaltungsmethoden() {
    }

    @Before("verwaltungsmethoden()")
    public void methodenaufrufProtokollieren(
            JoinPoint joinPoint) {

        LOGGER.info(
                "Methodenaufruf: "
                + joinPoint.getSignature().toShortString()
        );
    }

    @AfterThrowing(
            pointcut = "verwaltungsmethoden()",
            throwing = "fehler",
            argNames = "joinPoint,fehler"
    )
    public void fehlerProtokollieren(
            JoinPoint joinPoint,
            Throwable fehler) {

        LOGGER.warning(
                "Fehler in Methode: "
                + joinPoint.getSignature().toShortString()
                + " | Fehlertyp: "
                + fehler.getClass().getSimpleName()
        );
    }
}