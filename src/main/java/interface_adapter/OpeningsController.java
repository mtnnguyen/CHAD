package interface_adapter;

import java.util.List;

import entity.GameSummary;
import use_case.OpeningsInputBoundary;
import use_case.OpeningsRequestModel;

/** Receives the view's request and passes it to the Openings use case. */
public class OpeningsController {

    private final OpeningsInputBoundary interactor;

    public OpeningsController(OpeningsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(List<GameSummary> games, String username) {
        interactor.execute(new OpeningsRequestModel(games, username));
    }
}
