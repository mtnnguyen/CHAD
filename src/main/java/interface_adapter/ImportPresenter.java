package interface_adapter;

import use_case.ImportResponseModel;

public final class ImportPresenter {
    public ImportViewModel present(ImportResponseModel result, String source) {
        if (!result.importError().isEmpty()) {
            return new ImportViewModel(result.games(), "", source + " — " + result.importError(),
                    "Import failed", true);
        }
        if (result.imported() == 0) {
            return new ImportViewModel(result.games(), "", "No games found in " + source, "Import", false);
        }
        String status = " (+" + result.added() + " from " + source + ", "
                + result.duplicates() + " duplicates skipped)";
        String warning = result.saveError().isEmpty() ? ""
                : "Games were imported, but could not be saved.\n" + result.saveError();
        return new ImportViewModel(result.games(), status, warning, "Save failed", !warning.isEmpty());
    }
}
