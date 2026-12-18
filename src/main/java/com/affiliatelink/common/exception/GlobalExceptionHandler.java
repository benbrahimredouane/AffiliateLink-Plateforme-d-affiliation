package com.affiliatelink.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.core.AuthenticationException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ProblemDetail createProblem(
            HttpStatus status,
            String title,
            String detail,
            HttpServletRequest request
    ) {
        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(status, detail);

        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;
    }
    @ExceptionHandler(PostbackRateLimitExceededException.class)
    public ResponseEntity<ProblemDetail> handlePostbackRateLimit(
            PostbackRateLimitExceededException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.TOO_MANY_REQUESTS,
                "Postback Rate Limit Exceeded",
                exception.getMessage(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(exception.getRetryAfterSeconds()))
                .body(problem);
    }
    @ExceptionHandler(InvalidCommissionDicesstionException.class)
    public ProblemDetail handleAlreadyHandled(HttpServletRequest request , InvalidCommissionDicesstionException exception){
        return createProblem(HttpStatus.CONFLICT , "status change error ", exception.getMessage(), request);
    }
    @ExceptionHandler(CommissionAlreadyHandledException.class)
    public ProblemDetail handleAlreadyHandled(HttpServletRequest request , CommissionAlreadyHandledException exception){
        return createProblem(HttpStatus.CONFLICT , "Already handled ", exception.getMessage(), request);
    }
    @ExceptionHandler(CommissionNotFoundException.class)
    public ProblemDetail handlecommissionnotfound(HttpServletRequest request , CommissionNotFoundException exception){
        return createProblem(HttpStatus.NOT_FOUND , "Commission Not Found" , exception.getMessage(), request);
    }
    @ExceptionHandler(ParticipationNotActiveException.class)
    public ProblemDetail hanlePartnotactive(HttpServletRequest request , ParticipationNotActiveException exception){
        return createProblem(
                HttpStatus.CONFLICT,
                "Participation not active",
                exception.getMessage(),
                request
        );
    }    @ExceptionHandler(ParticipationNotFoundException.class)
    public ProblemDetail hanlePartNotFound(HttpServletRequest request , ParticipationNotFoundException exception){
        return createProblem(
                HttpStatus.NOT_FOUND,
                "Participation Not exists",
                exception.getMessage(),
                request
        );


    }    @ExceptionHandler(ParticipationAlreadyExistsException.class)
    public ProblemDetail hanlePartAlreadyExists(HttpServletRequest request , ParticipationAlreadyExistsException exception){
        return createProblem(
                HttpStatus.CONFLICT,
                "Participation Already there",
                exception.getMessage(),
                request
        );
    }
    @ExceptionHandler(BudgetExhaustedException.class)
    public ProblemDetail handleBudgetExhausted(HttpServletRequest request, BudgetExhaustedException exception) {
        return createProblem(HttpStatus.CONFLICT, "Budget Exhausted", exception.getMessage(), request);
    }

    @ExceptionHandler(MissingOrderAmountException.class)
    public ProblemDetail handleMissingOrderAmount(HttpServletRequest request, MissingOrderAmountException exception) {
        return createProblem(HttpStatus.BAD_REQUEST, "Order Amount Required", exception.getMessage(), request);
    }
    @ExceptionHandler(ClickNotFoundException.class)
    public ProblemDetail handleClickNotFound(HttpServletRequest request, ClickNotFoundException exception) {
        return createProblem(HttpStatus.NOT_FOUND, "Click Not Found", exception.getMessage(), request);
    }

    @ExceptionHandler(NotCampaignOwnerException.class)
    public ProblemDetail handleNotCampaignOwner(HttpServletRequest request, NotCampaignOwnerException exception) {
        return createProblem(HttpStatus.FORBIDDEN, "Not Your Campaign", exception.getMessage(), request);
    }

    @ExceptionHandler(AttributionWindowExpiredException.class)
    public ProblemDetail handleAttributionExpired(HttpServletRequest request, AttributionWindowExpiredException exception) {
        return createProblem(HttpStatus.CONFLICT, "Attribution Window Expired", exception.getMessage(), request);
    }

    @ExceptionHandler(ConversionTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(HttpServletRequest request, ConversionTypeMismatchException exception) {
        return createProblem(HttpStatus.CONFLICT, "Conversion Type Mismatch", exception.getMessage(), request);
    }
    @ExceptionHandler(CampaignNotActiveException.class)
    public ProblemDetail handleNotActive(HttpServletRequest request , CampaignNotActiveException exception ){
        return createProblem(
                HttpStatus.CONFLICT  ,
                "Campaign Not Active " ,
                exception.getMessage() ,
                request);
    }
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(HttpServletRequest request) {
        return createProblem(
                HttpStatus.UNAUTHORIZED,
                "Authentication Failed",
                "Invalid credentials or account is not active.",
                request);
    }
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ProblemDetail handleRefreshToken(InvalidRefreshTokenException exception, HttpServletRequest request){
        return createProblem(
                HttpStatus.UNAUTHORIZED ,
                "Invalid Refresh Token",
                "The refresh token is invalid, " +
                        "expired, or has already been used "
                ,request);

    }

    @ExceptionHandler(CampaignNotFoundException.class)
    public ProblemDetail handleCampaignNotFound(
            CampaignNotFoundException exception,
            HttpServletRequest request
    ) {
        return createProblem(
                HttpStatus.NOT_FOUND,
                "Campaign Not Found",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(OfferNotFoundException.class)
    public ProblemDetail handleOfferNotFound(
            OfferNotFoundException exception,
            HttpServletRequest request
    ) {
        return createProblem(
                HttpStatus.NOT_FOUND,
                "Offer Not Found",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(ProfileNotFoundException.class)
    public ProblemDetail handleProfileNotFound(
            ProfileNotFoundException exception,
            HttpServletRequest request
    ) {
        return createProblem(
                HttpStatus.NOT_FOUND,
                "Profile Not Found",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(AdvertiserNotActiveException.class)
    public ProblemDetail handleAdvertiserNotActive(
            AdvertiserNotActiveException exception,
            HttpServletRequest request
    ) {
        return createProblem(
                HttpStatus.CONFLICT,
                "Advertiser Not Active",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(StatusInvalidException.class)
    public ProblemDetail handleInvalidStatus(
            StatusInvalidException exception,
            HttpServletRequest request
    ) {
        return createProblem(
                HttpStatus.CONFLICT,
                "Invalid Status Transition",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(EmailExistException.class)
    public ProblemDetail handleEmailExist(
            EmailExistException exception,
            HttpServletRequest request
    ) {
        return createProblem(
                HttpStatus.CONFLICT,
                "Email Already Exists",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(DateExpiredException.class)
    public ProblemDetail handleDateExpired(
            DateExpiredException exception,
            HttpServletRequest request
    ) {
        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Campaign Date Expired",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail handleInvalidSort(
            PropertyReferenceException exception,
            HttpServletRequest request
    ) {
        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Invalid Sort Property",
                "Invalid sort property: " + exception.getPropertyName(),
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                "One or more request fields are invalid.",
                request
        );

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        problem.setProperty("errors", errors);

        return problem;
    }
}