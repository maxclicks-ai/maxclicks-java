package ai.maxclicks;

import java.util.List;

/** Callback invoked with any warnings the API returns for a call. */
@FunctionalInterface
public interface OnWarning {

    /**
     * @param warnings the non-empty list of warning messages
     * @param context  which call produced them
     */
    void onWarning(List<String> warnings, WarningContext context);
}
