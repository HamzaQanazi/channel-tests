package com.qa.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

/** Discover and search: TC_DSC_001-003, TC_SRC_001-003, TC_CAT_001-002. */
public class DiscoverChannelsTest extends ChannelBaseTest {

    @Test(groups = {"smoke", "regression", "discover"})
    public void TC_DSC_001_openChannelsPage() {
        Assert.assertTrue(driver.getCurrentUrl().contains("/main/channels"), "URL: " + driver.getCurrentUrl());
        Assert.assertTrue(channels.isEmptyStateShown() || !channels.followedNames().isEmpty(),
            "Neither the empty state nor a followed channel is shown on the Channels page");
    }

    @Test(groups = {"regression", "discover"})
    public void TC_DSC_002_emptyStateWhenNoChannelFollowed() {
        Assert.assertTrue(channels.isEmptyStateShown(), "'You're not following a channel yet' is not shown");
        Assert.assertTrue(channels.followedNames().isEmpty(), "The followed list is not empty");
    }

    @Test(groups = {"smoke", "regression", "discover"})
    public void TC_DSC_003_openDiscoverDialog() {
        channels.openDiscover();
        Assert.assertTrue(channels.isSectionShown("explore channels by categories"), "Categories section missing");
        Assert.assertTrue(channels.isSectionShown("most followed channels"), "'Most followed channels' section missing");
        Assert.assertTrue(channels.isSectionShown("most recent channels"), "'Most recent channels' section missing");
    }

    @Test(groups = {"smoke", "regression", "search"})
    public void TC_SRC_001_searchByFullNameAnyCase() {
        channels.openDiscover().search(MAIN);
        Assert.assertTrue(channels.hasCard(MAIN), "No card for " + MAIN);
        Assert.assertTrue(channels.subscribers(MAIN) >= 1, "Subscriber count is not shown");
        Assert.assertEquals(channels.cardButton(MAIN), "Follow");

        channels.search(MAIN.toUpperCase());
        Assert.assertTrue(channels.hasCard(MAIN), "Upper-case search did not find " + MAIN);
    }

    @Test(groups = {"regression", "search"})
    public void TC_SRC_002_searchByPartOfName() {
        channels.openDiscover().search("news");
        Assert.assertTrue(channels.hasCard(MAIN), "Search 'news' did not find " + MAIN);
    }

    @Test(groups = {"regression", "search", "negative"})
    public void TC_SRC_003_searchWithNoMatch() {
        channels.openDiscover().search(MAIN);
        Assert.assertTrue(channels.hasCard(MAIN), "Precondition: search is not answering (no card for " + MAIN + ")");

        channels.search(NO_MATCH);
        Assert.assertTrue(channels.isSearchNoResultsShown(), "'No results found' is not shown");
        Assert.assertEquals(channels.cardCount(), 0, "Channel cards are still shown");
    }

    @Test(groups = {"regression", "discover", "category"})
    public void TC_CAT_001_browseCategoryAndGoBack() {
        channels.openDiscover().openCategory(CATEGORY);
        Assert.assertTrue(channels.categoryBannerIs(CATEGORY), "The banner does not read 'Category " + CATEGORY + "'");
        Assert.assertTrue(channels.cardCount() > 0, "The category shows no channel card");

        channels.backFromCategory();
        Assert.assertTrue(channels.isCategoriesViewShown(CATEGORY), "The categories view is not shown after going back");
    }

    @Test(groups = {"regression", "follow", "category"})
    public void TC_CAT_002_followFromCategoryView() {
        channels.openDiscover().openCategory(CATEGORY);
        Assert.assertTrue(channels.hasCard(CATEGORY_CHANNEL), CATEGORY_CHANNEL + " is not in the category");
        Assert.assertTrue(channels.follow(CATEGORY_CHANNEL), "Button did not change to Unfollow");

        channels.closeDiscover();
        Assert.assertTrue(channels.isListed(CATEGORY_CHANNEL), CATEGORY_CHANNEL + " is not in the followed list");
    }
}
