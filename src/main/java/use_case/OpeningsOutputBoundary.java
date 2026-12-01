package use_case;

/** What the Openings use case calls to hand results outward; the presenter implements it. */
public interface OpeningsOutputBoundary {

    void present(OpeningsResponseModel response);
}
