package ma.enset.expedition.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("LoggingAspect, SecurityAspect")
public class SecurityAspect {
    @Around(value = "execution(* ma.enset.expedition..*.*(..)) && @annotation(secured)", argNames = "point,secured")
    public Object autoriser(ProceedingJoinPoint point, SecuredByAspect secured) throws Throwable {
        SecurityContext context = SecurityContext.getInstance();
        for (String role : secured.roles()) {
            if (context.hasRole(role)) {
                return point.proceed();
            }
        }
        throw new SecurityException("Accès refusé à " + point.getSignature().getName()
                + "() pour l'utilisateur " + context.getUsername());
    }
}
