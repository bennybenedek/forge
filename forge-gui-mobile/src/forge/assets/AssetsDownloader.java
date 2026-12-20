package forge.assets;

import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import forge.gui.GuiBase;
import forge.util.BuildInfo;
import org.apache.commons.lang3.StringUtils;

import com.badlogic.gdx.Gdx;
import com.google.common.collect.ImmutableList;

import forge.Forge;
import forge.gui.FThreads;
import forge.gui.download.GuiDownloadZipService;
import forge.gui.util.SOptionPane;
import forge.util.FileUtil;

import static forge.localinstance.properties.ForgeConstants.ADV_TEXTURE_BG_FILE;
import static forge.localinstance.properties.ForgeConstants.ASSETS_DIR;
import static forge.localinstance.properties.ForgeConstants.GITHUB_SNAPSHOT_URL;
import static forge.localinstance.properties.ForgeConstants.DEFAULT_SKINS_DIR;
import static forge.localinstance.properties.ForgeConstants.GITHUB_COMMITS_ATOM;
import static forge.localinstance.properties.ForgeConstants.GITHUB_FORGE_URL;
import static forge.localinstance.properties.ForgeConstants.GITHUB_RELEASES_ATOM;
import static forge.localinstance.properties.ForgeConstants.RELEASE_URL;
import static forge.localinstance.properties.ForgeConstants.RES_DIR;

public class AssetsDownloader {
    private final static ImmutableList<String> downloadIgnoreExit = ImmutableList.of("Download", "Ignore", "Exit");
    private final static ImmutableList<String> downloadExit = ImmutableList.of("Download", "Exit");

    public static void checkForUpdates(boolean exited, Runnable runnable) {
        if (exited)
            return;
        final String versionString = Forge.getDeviceAdapter().getVersionString();
        Forge.getSplashScreen().getProgressBar().setDescription("Checking for updates...");
        if (versionString.contains("GIT")) {
            if (!GuiBase.isAndroid()) {
                run(runnable);
                return;
            }
        }

        final String packageSize = GuiBase.isAndroid() ? "160MB" : "270MB";
        final String apkSize = "12MB";

        final boolean isSnapshots = versionString.contains("SNAPSHOT");
        final String snapsURL = GITHUB_SNAPSHOT_URL;
        // desktop and mobile-dev share the same package
        final String guiChannel = GuiBase.isAndroid() ? "forge/forge-gui-android/" : "forge/forge-gui-desktop/";
        final String releaseURL = RELEASE_URL +  guiChannel;
        // desktop and mobile-dev uses maven-metadata.xml on earlier releases
        final String versionText = GuiBase.isAndroid() ? snapsURL + "android-version.txt"
                : isSnapshots ? snapsURL + "version.txt" : releaseURL + "maven-metadata.xml";
        FileHandle assetsDir = Gdx.files.absolute(ASSETS_DIR);
        FileHandle resDir = Gdx.files.absolute(RES_DIR);
        FileHandle buildTxtFileHandle = GuiBase.isAndroid() ? Gdx.files.internal("build.txt") : Gdx.files.classpath("build.txt");
        final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        boolean verifyUpdatable = false;
        boolean mandatory = false;
        Date snapsTimestamp = null, buildTimeStamp = null;

        String message;
        boolean connectedToInternet = Forge.getDeviceAdapter().isConnectedToInternet();
        if (connectedToInternet) {
            //currently for desktop/mobile-dev release on github
            final String releaseTag = GuiBase.isAndroid() ? "" : Forge.getDeviceAdapter().getReleaseTag(GITHUB_RELEASES_ATOM);
            try {
                URL versionUrl = new URL(versionText);
                String version = GuiBase.isAndroid() || isSnapshots
                        ? FileUtil.readFileToString(versionUrl).trim() : releaseTag.replace("forge-", "");
                String filename = "";
                String installerURL = "";
                if (GuiBase.isAndroid()) {
                    if (!version.matches("[A-Za-z0-9][A-Za-z0-9._-]*")) {
                        throw new IOException("Invalid Android update version: " + version);
                    }
                    filename = "rogue-commander-android-" + version + ".apk";
                    installerURL = snapsURL + filename;
                } else {
                    //current release on github is tar.bz2, update this to jar installer in the future...
                    filename = isSnapshots ? "forge-installer-" + version + ".jar" : releaseTag.replace("forge-", "forge-gui-desktop-") + ".tar.bz2";
                    String releaseBZ2URL = GITHUB_FORGE_URL + "releases/download/" + releaseTag + "/" + filename;
                    String snapsBZ2URL = GITHUB_SNAPSHOT_URL + filename;
                    installerURL = isSnapshots ? snapsBZ2URL : releaseBZ2URL;
                }
                String snapsBuildDate = "", buildDate = "";
                if (GuiBase.isAndroid() || isSnapshots) {
                    URL url = new URL(snapsURL + (GuiBase.isAndroid() ? "android-build.txt" : "build.txt"));
                    snapsTimestamp = format.parse(FileUtil.readFileToString(url));
                    snapsBuildDate = snapsTimestamp.toString();
                    if (!GuiBase.isAndroid()) {
                        buildDate = BuildInfo.getTimestamp().toString();
                        verifyUpdatable = BuildInfo.verifyTimestamp(snapsTimestamp);
                    } else {
                        if (buildTxtFileHandle.exists()) {
                            buildTimeStamp = format.parse(buildTxtFileHandle.readString());
                            buildDate = buildTimeStamp.toString();
                            verifyUpdatable = snapsTimestamp.after(buildTimeStamp);
                        } else {
                            //fallback to old version comparison
                            verifyUpdatable = !StringUtils.isEmpty(version) && !versionString.equals(version);
                        }
                    }
                } else {
                    verifyUpdatable = !StringUtils.isEmpty(version) && !versionString.equals(version);
                }

                if (verifyUpdatable) {
                    Forge.getSplashScreen().prepareForDialogs();

                    message = "A new version of Rogue Commander is available.\n(v." + version + " | " + snapsBuildDate + ")\n" +
                            "You are currently on an older version.\n(v." + versionString + " | " + buildDate + ")\n" +
                            "Would you like to update to the new version now?";
                    if (!Forge.getDeviceAdapter().isConnectedToWifi()) {
                        message += " If so, you may want to connect to wifi first. The download is around " + (GuiBase.isAndroid() ? apkSize : packageSize) + ".";
                    }
                    if (isSnapshots) // this is for snaps initial info
                        message += Forge.getDeviceAdapter().getLatestChanges(GITHUB_COMMITS_ATOM, buildTimeStamp, snapsTimestamp);
                    //failed to grab latest github tag
                    if (!GuiBase.isAndroid() && !isSnapshots && releaseTag.isEmpty()) {
                        if (!GuiBase.isAndroid())
                            run(runnable);
                    } else if (SOptionPane.showConfirmDialog(message, "New Version Available", "Update Now", "Update Later", true, true)) {
                        boolean android = GuiBase.isAndroid();
                        String downloadDir = android ? Gdx.files.local("updates").file().getAbsolutePath() + "/"
                                : Forge.getDeviceAdapter().getDownloadsDir();
                        String installer = new GuiDownloadZipService("", "update", installerURL,
                                downloadDir, null, Forge.getSplashScreen().getProgressBar()).download(android ? "update.apk" : filename);
                        if (installer != null && Forge.getDeviceAdapter().openFile(installer)) {
                            Forge.isMobileAdventureMode = Forge.advStartup;
                            Forge.exitAnimation(false);
                            return;
                        }
                        String failure = android && installer != null
                                ? "Could not open the Android package installer."
                                : "Could not download update.";
                        SOptionPane.showOptionDialog(failure + " Press OK to proceed without update.",
                                "Update Failed", null, ImmutableList.of("Ok"));
                        if (!android) {
                            run(runnable);
                            return;
                        }
                    }
                } else {
                    if (!GuiBase.isAndroid()) {
                        run(runnable);
                        return;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (!GuiBase.isAndroid()) {
                    run(runnable);
                    return;
                }
            }
        } else {
            if (!GuiBase.isAndroid()) {
                run(runnable);
                return;
            }
        }
        // non android don't have seperate package to check
        if (!GuiBase.isAndroid()) {
            run(runnable);
            return;
        }
        // Android assets fallback
        String build = "";

        //see if assets need updating
        FileHandle advBG = Gdx.files.absolute(DEFAULT_SKINS_DIR).child(ADV_TEXTURE_BG_FILE);
        if (!advBG.exists()) {
            FileHandle deleteVersion = assetsDir.child("version.txt");
            if (deleteVersion.exists())
                deleteVersion.delete();
            FileHandle deleteBuild = resDir.child("build.txt");
            if (deleteBuild.exists())
                deleteBuild.delete();
        }

        FileHandle versionFile = assetsDir.child("version.txt");
        if (!versionFile.exists()) {
            try {
                versionFile.file().createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                Forge.isMobileAdventureMode = Forge.advStartup;
                Forge.exitAnimation(false); //can't continue if this fails
                return;
            }
        } else if (versionString.equals(FileUtil.readFileToString(versionFile.file())) && FSkin.getSkinDir() != null) {
            run(runnable);
            return; //if version matches what had been previously saved and FSkin isn't requesting assets download, no need to download assets
        }

        FileHandle resBuildDate = resDir.child("build.txt");
        if (buildTxtFileHandle.exists() && resBuildDate.exists()) {
            String buildString = buildTxtFileHandle.readString();
            String target = resBuildDate.readString();
            try {
                Date buildDate = format.parse(buildString);
                Date targetDate = format.parse(target);
                // if res folder has same build date then continue loading assets
                if (buildDate.equals(targetDate) && versionString.equals(FileUtil.readFileToString(versionFile.file()))) {
                    run(runnable);
                    return;
                }
                mandatory = true;
                build += "\nInstalled resources date: " + target + "\n";
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        //allow deletion on Android 10 or if using app-specific directory
        boolean allowDeletion = Forge.androidVersion < 30 || GuiBase.isUsingAppDirectory();

        Forge.getSplashScreen().prepareForDialogs(); //ensure colors set up for showing message dialogs

        final boolean hasResources = advBG.exists() && FSkin.getAllSkins() != null
                && !FileUtil.readFileToString(versionFile.file()).isEmpty();
        final FileHandle failedFile = assetsDir.child("update-failed.txt");
        final boolean failedDownload = failedFile.exists() && versionString.equals(FileUtil.readFileToString(failedFile.file()));
        final boolean canIgnoreDownload = hasResources && (!mandatory || !connectedToInternet || failedDownload);

        if (!connectedToInternet) {
            message = "Updated resource files cannot be downloaded due to lack of internet connection.\n\n";
            if (canIgnoreDownload) {
                message += "You can continue without this download, but you may miss out on card fixes or experience other problems.";
            } else {
                message += "The resource files must be installed before the app can start.";
            }
            switch (SOptionPane.showOptionDialog(message, "No Internet Connection", null, ImmutableList.of("Ok"))) {
                default: {
                    if (!canIgnoreDownload) {
                        Forge.isMobileAdventureMode = Forge.advStartup;
                        Forge.exitAnimation(false); //exit if can't ignore download
                    }
                }
            }
            return;
        }

        //prompt user whether they wish to download the updated resource files
        message = "There are updated resource files to download. " +
                "This download is around " + packageSize + ", ";
        if (Forge.getDeviceAdapter().isConnectedToWifi()) {
            message += "which shouldn't take long if your wifi connection is good.";
        } else {
            message += "so it's highly recommended that you connect to wifi first.";
        }
        final List<String> options;
        message += "\n\n";
        if (canIgnoreDownload) {
            message += "If you choose to ignore this download, you may miss out on card fixes or experience other problems.";
            options = downloadIgnoreExit;
        } else {
            message += "The resource files must be installed before the app can start.";
            options = downloadExit;
        }

        switch (SOptionPane.showOptionDialog(message + build, "", null, options)) {
            case 1:
                if (!canIgnoreDownload) {
                    Forge.isMobileAdventureMode = Forge.advStartup;
                    Forge.exitAnimation(false); //exit if can't ignore download
                    return;
                } else {
                    run(runnable);
                    return;
                }
            case 2:
                Forge.isMobileAdventureMode = Forge.advStartup;
                Forge.exitAnimation(false);
                return;
        }

        final GuiDownloadZipService service = new GuiDownloadZipService("", "resource files", snapsURL + "assets.zip",
                ASSETS_DIR, RES_DIR, Forge.getSplashScreen().getProgressBar(), allowDeletion);
        final FileHandle archive = assetsDir.child("temp.zip");
        final String zipFile = service.download(archive.name());
        if (zipFile == null) {
            //nothing was replaced, so keep the old version and offer the update again next launch
            archive.delete();
            if (hasResources) {
                try {
                    failedFile.writeString(versionString, false);
                } catch (GdxRuntimeException e) {
                    // The previous installation is still usable even if the retry marker cannot be saved.
                    e.printStackTrace();
                }
            }
            SOptionPane.showOptionDialog("Could not download the update. It will be offered again next time." +
                    (hasResources ? "" : " Forge cannot start without these files."),
                    "Update Failed", null, ImmutableList.of("Ok"));
            if (hasResources) {
                run(runnable);
            } else {
                Forge.isMobileAdventureMode = Forge.advStartup;
                Forge.exitAnimation(false);
            }
            return;
        }
        // Extraction can replace files before it fails or the app is interrupted.
        failedFile.delete();
        final boolean canInstall = !versionFile.exists() || versionFile.delete();
        if (!canInstall || !service.extract(zipFile) || archive.exists()) {
            archive.delete();
            SOptionPane.showOptionDialog("Some resource files could not be installed. " +
                    "Check your free space and retry when you next start the app.",
                    "Update Failed", null, ImmutableList.of("Ok"));
            Forge.isMobileAdventureMode = Forge.advStartup;
            Forge.exitAnimation(false);
            return;
        }

        if (allowDeletion)
            FSkinFont.deleteCachedFiles(); //delete cached font files in case any skin's .ttf file changed

        //reload light version of skin after assets updated
        FThreads.invokeInEdtAndWait(() -> {
            FSkinFont.updateAll(); //update all fonts used by splash screen
            FSkin.loadLight(FSkin.getName(), Forge.getSplashScreen());
        });

        //save version string to file once assets finish downloading
        //so they don't need to be re-downloaded until you upgrade again
        FileUtil.writeFile(versionFile.file(), versionString);
        // auto restart after update
        Forge.isMobileAdventureMode = Forge.advStartup;
        Forge.exitAnimation(true);
    }

    private static void run(Runnable toRun) {
        if (toRun != null) {
            if (!GuiBase.isAndroid()) {
                Forge.getSplashScreen().getProgressBar().setDescription("Loading game resources...");
            }
            FThreads.invokeInBackgroundThread(toRun);
            return;
        }
        if (!GuiBase.isAndroid()) {
            Forge.isMobileAdventureMode = Forge.advStartup;
            Forge.exitAnimation(false);
        }
    }
}
