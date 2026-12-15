package com.qa.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Posts, reactions and notifications of a followed channel: TC_RCT_001-003, TC_PST_001, TC_NTF_001.
 * Reactions go on post 0 (the newest). Teardown removes any reaction User A left.
 */
public class ChannelPostsTest extends ChannelBaseTest {

    private static final int POST = 0;

    @Test(groups = {"smoke", "regression", "reaction"})
    public void TC_RCT_001_addReaction() {
        followMainAndOpen();
        int before = channels.chipCount(POST, "love");

        channels.openPicker(POST);
        Assert.assertEquals(channels.pickerSize(POST), 5, "The picker should offer 5 reactions");
        channels.chooseReaction(POST, LOVE);

        Assert.assertTrue(channels.ownReactionBecame(POST, "Love"), "The button does not show 'Love'");
        Assert.assertTrue(channels.chipCountBecame(POST, "love", before + 1), "Love chip did not go up from " + before);
    }

    @Test(groups = {"regression", "reaction"})
    public void TC_RCT_002_removeOwnReaction() {
        followMainAndOpen();
        int before = channels.chipCount(POST, "love");
        channels.react(POST, LOVE);
        Assert.assertTrue(channels.ownReactionBecame(POST, "Love"), "Setup: reaction was not added");

        channels.removeOwnReaction(POST);
        Assert.assertTrue(channels.ownReactionBecame(POST, ""), "The own reaction is still shown");
        Assert.assertTrue(channels.hasAddReactionButton(POST), "'Add reaction' did not come back");
        Assert.assertTrue(channels.chipCountBecame(POST, "love", before), "Love chip did not go back to " + before);
    }

    @Test(groups = {"regression", "reaction"})
    public void TC_RCT_003_reactionSurvivesReload() {
        followMainAndOpen();
        int before = channels.chipCount(POST, "love");
        channels.react(POST, LOVE);
        Assert.assertTrue(channels.ownReactionBecame(POST, "Love"), "Setup: reaction was not added");

        channels.reload();
        Assert.assertTrue(channels.isListed(MAIN), "Setup: channel is not listed after the reload");
        channels.openChannel(MAIN);
        Assert.assertTrue(channels.ownReactionBecame(POST, "Love"), "The reaction is gone after a reload");
        Assert.assertTrue(channels.chipCountBecame(POST, "love", before + 1), "Love chip is not " + (before + 1));
    }

    @Test(groups = {"regression", "posts"})
    public void TC_PST_001_postsNewestFirst() {
        followMainAndOpen();
        List<String> dates = channels.postDates();
        Assert.assertTrue(dates.size() >= 2, "Need at least 2 posts to compare, found " + dates.size());

        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a", Locale.ENGLISH);
        LocalDateTime previous = null;
        for (String text : dates) {
            LocalDateTime current = LocalDateTime.parse(text.replace(' ', ' ').replace(' ', ' '), format);
            if (previous != null) {
                Assert.assertFalse(current.isAfter(previous), "Post dated " + text + " is listed after an older post: " + dates);
            }
            previous = current;
        }
    }

    @Test(groups = {"regression", "notification"})
    public void TC_NTF_001_turnNotificationsOff() {
        followMainAndOpen();
        Assert.assertEquals(channels.openHeaderMenu().notificationItem(), "Turn off notifications");

        channels.clickNotificationItem();
        Assert.assertTrue(channels.notificationItemBecame("Turn on notifications"),
            "The menu does not offer 'Turn on notifications' after switching them off");
        // teardown switches notifications back on
    }
}
