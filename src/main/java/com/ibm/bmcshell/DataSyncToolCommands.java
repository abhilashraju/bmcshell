package com.ibm.bmcshell;

import java.io.IOException;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellMethodAvailability;
import org.springframework.shell.standard.ShellOption;

/**
 * Commands wrapping the datasynctool command line utility of
 * phosphor-data-sync.
 *
 * Note: sync, status, enable/disable and watchingPaths operations require the
 * DataSync services to be running on the BMC.
 */
@ShellComponent
public class DataSyncToolCommands extends CommonCommands {
    private static final String TOOL = "datasynctool";

    protected DataSyncToolCommands() throws IOException {
    }

    /**
     * Display the status of data sync
     *
     * Example: datasync.status
     * Example: datasync.status --json
     */
    @ShellMethod(key = "datasync.status", value = "Display the status of data sync")
    @ShellMethodAvailability("availabilityCheck")
    protected void status(@ShellOption(value = { "--json", "-j" }, defaultValue = "false") boolean json) {
        scmd(TOOL + " -s" + (json ? " -j" : ""));
    }

    /**
     * Start a full sync to the sibling BMC
     *
     * Example: datasync.full-sync
     */
    @ShellMethod(key = "datasync.full-sync", value = "Start a full sync to the sibling BMC")
    @ShellMethodAvailability("availabilityCheck")
    protected void fullSync() {
        scmd(TOOL + " -f");
    }

    /**
     * Enable sync
     *
     * Example: datasync.enable
     */
    @ShellMethod(key = "datasync.enable", value = "Enable data sync")
    @ShellMethodAvailability("availabilityCheck")
    protected void enableSync() {
        scmd(TOOL + " -e");
    }

    /**
     * Disable sync
     *
     * Example: datasync.disable
     */
    @ShellMethod(key = "datasync.disable", value = "Disable data sync")
    @ShellMethodAvailability("availabilityCheck")
    protected void disableSync() {
        scmd(TOOL + " -d");
    }

    /**
     * Display a summary of recent DataSync sync failure logs
     *
     * Example: datasync.sync-failure
     * Example: datasync.sync-failure --count 5 --trace
     */
    @ShellMethod(key = "datasync.sync-failure", value = "Display a summary of recent DataSync sync failure logs")
    @ShellMethodAvailability("availabilityCheck")
    protected void syncFailure(
            @ShellOption(value = { "--count", "-n" }, defaultValue = "1", help = "Number of most recent logs") int count,
            @ShellOption(value = { "--trace", "-T" }, defaultValue = "false", help = "Include trace lines") boolean trace) {
        if (count < 1) {
            System.out.println("count must be a positive integer");
            return;
        }
        scmd(TOOL + " -S " + count + (trace ? " -T" : ""));
    }

    /**
     * Run a dry-run sync to the sibling BMC to test the rsync/stunnel setup
     *
     * Example: datasync.test-sync
     * Example: datasync.test-sync --trace
     */
    @ShellMethod(key = "datasync.test-sync", value = "Run a dry-run sync to the sibling BMC (tests rsync/stunnel setup)")
    @ShellMethodAvailability("availabilityCheck")
    protected void testSync(
            @ShellOption(value = { "--trace", "-T" }, defaultValue = "false", help = "Include trace lines on failure") boolean trace) {
        scmd(TOOL + " -t" + (trace ? " -T" : ""));
    }

    /**
     * List all configured paths for syncing
     *
     * Example: datasync.list-config-paths
     */
    @ShellMethod(key = "datasync.list-config-paths", value = "List all configured paths for syncing")
    @ShellMethodAvailability("availabilityCheck")
    protected void listConfigPaths() {
        scmd(TOOL + " -l");
    }

    /**
     * Get data-sync configuration for a specific (existing) absolute path
     *
     * Example: datasync.get-sync-cfg /var/lib/phosphor-logging
     */
    @ShellMethod(key = "datasync.get-sync-cfg", value = "Get data-sync configuration for a specific path")
    @ShellMethodAvailability("availabilityCheck")
    protected void getSyncCfg(String path) {
        if (!isSafePath(path)) {
            return;
        }
        scmd(TOOL + " -g " + quote(path));
    }

    /**
     * List actively watched paths, or check if a specific path is being watched
     *
     * Example: datasync.watching-paths
     * Example: datasync.watching-paths /var/lib/phosphor-logging
     */
    @ShellMethod(key = "datasync.watching-paths", value = "List actively watching paths, or check if a path is watched")
    @ShellMethodAvailability("availabilityCheck")
    protected void watchingPaths(@ShellOption(defaultValue = "") String path) {
        if (path.isEmpty()) {
            scmd(TOOL + " -w");
            return;
        }
        if (!isSafePath(path)) {
            return;
        }
        scmd(TOOL + " -w " + quote(path));
    }

    /**
     * Display help for datasynctool
     *
     * Example: datasync.help
     */
    @ShellMethod(key = "datasync.help", value = "Display help for datasynctool")
    @ShellMethodAvailability("availabilityCheck")
    protected void help() {
        scmd(TOOL + " --help");
    }

    /**
     * Execute custom datasynctool arguments
     *
     * Example: datasync.custom "-s -j"
     *
     * @param args The arguments to pass to datasynctool
     */
    @ShellMethod(key = "datasync.custom", value = "Execute datasynctool with custom arguments")
    @ShellMethodAvailability("availabilityCheck")
    protected void custom(String args) {
        scmd(TOOL + " " + args);
    }

    private static boolean isSafePath(String path) {
        if (!path.startsWith("/") || !path.matches("[A-Za-z0-9_./@:+,=-]+")) {
            System.out.println("path must be an absolute path with no special characters");
            return false;
        }
        return true;
    }

    private static String quote(String path) {
        return "'" + path + "'";
    }
}
