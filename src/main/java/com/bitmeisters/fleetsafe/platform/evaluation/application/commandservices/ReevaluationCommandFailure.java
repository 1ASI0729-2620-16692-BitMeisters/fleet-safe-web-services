package com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices;

public sealed interface ReevaluationCommandFailure
    permits ReevaluationCommandFailure.AuthorizationNotFound,
        ReevaluationCommandFailure.NotBlocked,
        ReevaluationCommandFailure.IncidentNotFound,
        ReevaluationCommandFailure.IncidentNotOfVehicle,
        ReevaluationCommandFailure.IncidentStillOpen,
        ReevaluationCommandFailure.InspectionNotFound,
        ReevaluationCommandFailure.NothingToEvaluate{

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
            return "evaluation.authorization.error.not-blocked";
        }
    }

    record IncidentNotFound() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.authorization.error.incident-not-found";
        }
    }

    record IncidentNotOfVehicle() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.authorization.error.incident-not-of-vehicle";
        }
    }

    record IncidentStillOpen() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.authorization.error.incident-still-open";
        }
    }

    record InspectionNotFound() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.authorization.error.inspection-not-found";
        }
    }

    record NothingToEvaluate() implements ReevaluationCommandFailure{
        @Override
        public String messageKey(){
            return "evaluation.authorization.error.nothing-to-evalute";
        }
    }
}

