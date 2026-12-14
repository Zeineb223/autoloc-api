package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;

import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("execution(* tn.esprit.autoloc.service..*(..))")
    public void serviceMethods() {
    }

    // 1. Before
    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {

        log.info("BEFORE : Début de la méthode {}",
                joinPoint.getSignature().getName());
    }

    // 2. After
    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {

        log.info("AFTER : Fin de la méthode {}",
                joinPoint.getSignature().getName());
    }

    // 3. AfterReturning
    @AfterReturning("serviceMethods()")
    public void logAfterReturning(JoinPoint joinPoint) {

        log.info("AFTER RETURNING : Méthode {} exécutée avec succès",
                joinPoint.getSignature().getName());
    }

    // 4. AfterThrowing
    @AfterThrowing(
            pointcut = "serviceMethods()",
            throwing = "exception"
    )
    public void logAfterThrowing(
            JoinPoint joinPoint,
            Throwable exception) {

        log.error("AFTER THROWING : Erreur dans la méthode {} : {}",
                joinPoint.getSignature().getName(),
                exception.getClass().getSimpleName());
    }

    // 5. Around
    @Around("serviceMethods()")
    public Object logAround(
            ProceedingJoinPoint joinPoint) throws Throwable {

        long debut = System.currentTimeMillis();

        log.info("AROUND : Début de la méthode {}",
                joinPoint.getSignature().getName());

        try {
            return joinPoint.proceed();

        } finally {

            long duree = System.currentTimeMillis() - debut;

            log.info("AROUND : Durée d'exécution de {} : {} ms",
                    joinPoint.getSignature().getName(),
                    duree);
        }
    }
}