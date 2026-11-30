package use_case;

/** What the controller calls to run the Openings use case. */
public interface OpeningsInputBoundary {

    void execute(OpeningsRequestModel request);
}
