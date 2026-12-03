package interface_adapter;

import use_case.DeleteResponseModel;

public final class DeletePresenter {
    public DeleteViewModel present(DeleteResponseModel response) {
        return new DeleteViewModel(response.games(), response.deleted(),
                response.deleted() ? "Selected games deleted from your local library." : response.error());
    }
}
