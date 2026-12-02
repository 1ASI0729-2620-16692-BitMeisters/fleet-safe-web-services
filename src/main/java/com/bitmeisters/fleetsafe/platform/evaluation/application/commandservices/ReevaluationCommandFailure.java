package com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices;

public sealed interface ReevaluationCommandFailure
    permits ReevaluationCommandFailure.AuthorizationNotFound,
        ReevaluationCommandFailure.NotBlocked,
        ReevaluationCommandFailure.IncidentNotFound,
        ReevaluationCommandFailure.IncidentNotOfVehicle,
        ReevaluationCommandFailure.IncidentStillOpen,
        ReevaluationCommandFailure.InspectionNotFound,
        ReevaluationCommandFailure.NothingToEvaluate,
        ReevaluationCommandFailure.CorrectionPending{

    String messageKey();

    record AuthorizationNotFound() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.authorization.error.not-found";
        }
    }

    record NotBlocked() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.reevaluation.error.not-blocked";
        }
    }

    record IncidentNotFound() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.reevaluation.error.incident-not-found";
        }
    }

    record IncidentNotOfVehicle() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.reevaluation.error.incident-not-of-vehicle";
        }
    }

    record IncidentStillOpen() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.reevaluation.error.incident-still-open";
        }
    }

    record CorrectionPending() implements ReevaluationCommandFailure {
        @Override
        public String messageKey() {
            return "evaluation.reevaluation.error.correction-pending";
        }
    }

    record InspectionNotFound() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.error.inspection-not-found";
        }
    }

    record NothingToEvaluate() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.error.nothing-to-evaluate";
        }
    }
}

