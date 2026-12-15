package com.qa.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

/** Follow, unfollow and the followed list: TC_FOL_001-008, TC_LST_001-002. */
public class FollowChannelTest extends ChannelBaseTest {

    @Test(groups = {"smoke", "regression", "follow"})
    public void TC_FOL_001_followFromDiscover() {
        channels.openDiscover().search(MAIN);
        Assert.assertTrue(channels.hasCard(MAIN), "No card for " + MAIN);
        int before = channels.subscribers(MAIN);

        Assert.assertTrue(channels.follow(MAIN), "Button did not change to Unfollow");

        // the Discover card keeps its old count while the dialog is open; the followed list shows the new one
        channels.closeDiscover();
        Assert.assertTrue(channels.isListed(MAIN), MAIN + " is not in the followed list: " + channels.followedNames());
        Assert.assertTrue(channels.listedSubscribersBecame(MAIN, before + 1),
            "The followed list does not show " + (before + 1) + " subscribers (was " + before + ")");
    }

    @Test(groups = {"regression", "follow"})
    public void TC_FOL_002_followedChannelAppearsInList() {
        channels.followFromDiscover(MAIN);
        Assert.assertTrue(channels.cardButtonBecame(MAIN, "Unfollow"), "Setup: follow did not work");
        channels.closeDiscover();
        Assert.assertTrue(channels.isListed(MAIN), MAIN + " is not in the followed list: " + channels.followedNames());
    }

    @Test(groups = {"regression", "follow"})
    public void TC_FOL_003_openFollowedChannel() {
        followMainAndOpen();
        Assert.assertEquals(channels.channelName(), MAIN);
        Assert.assertTrue(channels.headerShowsCreator(), "The header does not show 'Created by ...'");
        Assert.assertTrue(channels.postCount() > 0, "No post is listed");
        Assert.assertTrue(channels.detailMatches("Created by", ".+"), "Details: 'Created by' is empty");
        Assert.assertTrue(channels.detailMatches("Category", ".+"), "Details: 'Category' is empty");
        Assert.assertTrue(channels.detailMatches("subscribers", "\\d+"), "Details: 'subscribers' is not a number");
        Assert.assertTrue(channels.detailMatches("posts", "\\d+"), "Details: 'posts' is not a number");
    }

    @Test(groups = {"regression", "follow"})
    public void TC_FOL_004_unfollowFromDiscover() {
        channels.openDiscover().search(MAIN);
        Assert.assertTrue(channels.hasCard(MAIN), "No card for " + MAIN);
        int before = channels.subscribers(MAIN);
        Assert.assertTrue(channels.follow(MAIN), "Setup: follow did not work");

        channels.clickCardButton(MAIN);
        Assert.assertTrue(channels.cardButtonBecame(MAIN, "Follow"), "Button did not change back to Follow");
        channels.closeDiscover();
        Assert.assertTrue(channels.isNotListed(MAIN), MAIN + " is still in the followed list");

        // the card keeps a stale count inside one dialog session, so look it up again
        channels.openDiscover().search(MAIN);
        Assert.assertTrue(channels.hasCard(MAIN), "No card for " + MAIN);
        Assert.assertTrue(channels.subscribersBecame(MAIN, before), "Subscriber count did not go back to " + before);
    }

    @Test(groups = {"regression", "follow"})
    public void TC_FOL_005_unfollowFromDetailsPanel() {
        followMainAndOpen();
        int before = Integer.parseInt(channels.detail("subscribers"));

        channels.clickDetailsButton();
        Assert.assertTrue(channels.detailsButtonBecame("Follow"), "Details button did not change to Follow");
        Assert.assertTrue(channels.detailBecame("subscribers", before - 1), "Subscribers did not go down from " + before);
    }

    @Test(groups = {"regression", "follow"})
    public void TC_FOL_006_followAndUnfollowSurviveReload() {
        channels.followFromDiscover(MAIN).closeDiscover();
        channels.reload();
        Assert.assertTrue(channels.isListed(MAIN), MAIN + " is not listed after a reload");
        channels.openChannel(MAIN);
        Assert.assertEquals(channels.detailsButton(), "Unfollow");

        channels.clickDetailsButton();
        Assert.assertTrue(channels.detailsButtonBecame("Follow"), "Unfollow did not work");
        channels.reload();
        Assert.assertTrue(channels.isNotListed(MAIN), MAIN + " is listed again after a reload");
    }

    /** Known bug on rb 2.183.2: the main area keeps "You're not following a channel yet" after the first follow. */
    @Test(groups = {"regression", "follow", "known-bug"})
    public void TC_FOL_007_emptyStateGoneAfterFollowing() {
        channels.followFromDiscover(MAIN);
        Assert.assertTrue(channels.cardButtonBecame(MAIN, "Unfollow"), "Setup: follow did not work");
        channels.closeDiscover();
        Assert.assertTrue(channels.isListed(MAIN), "Setup: channel is not in the list");
        Assert.assertTrue(channels.isEmptyStateGone(), "'You're not following a channel yet' is still shown");
    }

    /** Seen once on rb 2.183.2, reproduce manually before trusting this test. */
    @Test(groups = {"regression", "follow", "known-bug"})
    public void TC_FOL_008_reFollowFromDetailsKeepsPostsUsable() {
        followMainAndOpen();
        channels.clickDetailsButton();
        Assert.assertTrue(channels.detailsButtonBecame("Follow"), "Setup: unfollow did not work");
        channels.clickDetailsButton();
        Assert.assertTrue(channels.detailsButtonBecame("Unfollow"), "Setup: re-follow did not work");

        Assert.assertTrue(channels.hasAddReactionButton(0), "Posts have no 'Add reaction' button after re-following");
    }

    @Test(groups = {"regression", "list"})
    public void TC_LST_001_filterFollowedByName() {
        channels.followFromDiscover(MAIN).closeDiscover();
        channels.filterList("news");
        Assert.assertTrue(channels.isListed(MAIN), MAIN + " disappeared from the list for filter 'news'");
    }

    @Test(groups = {"regression", "list", "negative"})
    public void TC_LST_002_filterWithNoMatch() {
        channels.followFromDiscover(MAIN).closeDiscover();
        Assert.assertTrue(channels.isListed(MAIN), "Setup: channel is not in the list");
        channels.filterList(NO_MATCH);
        Assert.assertTrue(channels.isListNoResultsShown(), "'No results found' is not shown");
        Assert.assertTrue(channels.followedNames().isEmpty(), "A channel is still listed");
    }
}
