package com.qa.tests;

import com.qa.config.ConfigReader;
import com.qa.config.User;
import com.qa.pages.ChannelsPage;
import com.qa.pages.HomePage;
import com.qa.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Channel tests: log in as User A, open Channels and make sure User A follows nothing. Teardown puts the account
 * back (removes own reactions, switches notifications on, unfollows every channel), pass or fail.
 *
 * Channels are owned by other people, so a test can only follow, react and read; the fixed channel names come
 * from config.properties.
 */
public abstract class ChannelBaseTest extends BaseTest {

    protected static final String MAIN = ConfigReader.get("channel.main");
    protected static final String CATEGORY = ConfigReader.get("channel.category");
    protected static final String CATEGORY_CHANNEL = ConfigReader.get("channel.categoryChannel");
    /** The character Rainbow shows for the "Love" reaction. */
    protected static final String LOVE = "❤";
    protected static final String NO_MATCH = "zzqxj98765";

    protected ChannelsPage channels;

    @BeforeMethod(alwaysRun = true)
    public void loginAndOpenChannels() {
        channels = null; // a failed login below must not leave the previous test's (closed) browser behind
        new LoginPage(driver).open().loginAs(User.A);
        if (!new HomePage(driver).isLoaded()) {
            // Rainbow is sometimes slow to answer a login: reload once; log in again only if the form is shown
            driver.navigate().refresh();
            LoginPage login = new LoginPage(driver);
            if (login.isEmailStepShown()) {
                login.loginAs(User.A);
            }
            Assert.assertTrue(new HomePage(driver).isLoaded(), "Setup: User A could not log in (after one retry)");
        }
        ChannelsPage page = new ChannelsPage(driver).open();
        page.unfollowAll(); // a crashed earlier run may have left channels followed
        channels = page;
    }

    @AfterMethod(alwaysRun = true)
    public void restoreAccount() {
        if (channels != null) {
            channels.cleanUpQuietly();
        }
    }

    /** Setup helper: follow MAIN through Discover, close the dialog and open the channel. */
    protected void followMainAndOpen() {
        channels.followFromDiscover(MAIN);
        Assert.assertTrue(channels.cardButtonBecame(MAIN, "Unfollow"), "Setup: following " + MAIN + " did not work");
        channels.closeDiscover();
        Assert.assertTrue(channels.isListedAfterRefresh(MAIN),
            "Setup: " + MAIN + " is not in the followed list: " + channels.followedNames());
        channels.openChannel(MAIN);
    }
}
