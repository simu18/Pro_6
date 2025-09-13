package ru.ifmo.se.dto.response;

import ru.ifmo.se.model.City;
import ru.ifmo.se.model.Government;

import java.util.List;

/**
 * A helper class for creating standardized server response objects.
 */
public class ResponseBuilder {

    public static GeneralResponse createSuccessResponse(String message) {
        return new GeneralResponse(true, message);
    }

    public static GeneralResponse createErrorResponse(String message) {
        return new GeneralResponse(false, message);
    }

    public static ShowResponse createShowResponse(List<City> cities) {
        return new ShowResponse(cities);
    }

    public static InfoResponse createInfoResponse(String infoString) {
        return new InfoResponse(infoString);
    }

    public static HelpResponse createHelpResponse(String helpManual) {
        return new HelpResponse(helpManual);
    }

    public static FilterResponse createFilterResponse(List<City> cities) {
        return new FilterResponse(cities);
    }

    public static HeadResponse createHeadResponse(City city) {
        return new HeadResponse(city);
    }

    public static PrintGovernmentResponse createPrintGovernmentResponse(List<Government> governments) {
        return new PrintGovernmentResponse(governments);
    }
}