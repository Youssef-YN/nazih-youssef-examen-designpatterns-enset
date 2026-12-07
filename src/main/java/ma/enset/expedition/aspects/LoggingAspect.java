package ma.enset.expedition.aspects;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class LoggingAspect {
    private static final Logger LOGGER = Logger.getLogger(LoggingAspect.class.getName());

    static {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tT.%1$tL %4$s %5$s%n");
        try {
            Files.createDirectories(Path.of("target"));
            FileHandler handler = new FileHandler("target/expedition.log");
            handler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(handler);
            LOGGER.setUseParentHandlers(false);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Pointcut("execution(* ma.enset.expedition..*.*(..))"
            + " && !within(ma.enset.expedition.aspects..*)"
            + " && !within(ma.enset.expedition.Application)"
            + " && !within(ma.enset.expedition.ui..*)")
    public void methodesDuModele() {
    }

    @AfterReturning("methodesDuModele()")
    public void succes(JoinPoint joinPoint) {
        LOGGER.info(joinPoint.getSignature().toShortString() + " : succès");
    }

    @AfterThrowing(pointcut = "methodesDuModele()", throwing = "e")
    public void exception(JoinPoint joinPoint, Throwable e) {
        LOGGER.warning(joinPoint.getSignature().toShortString() + " : exception " + e.getMessage());
    }
}
