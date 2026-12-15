package com.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The Channels section: followed-channels feed, the "Discover new channels" dialog, an open channel (posts,
 * reactions, details panel, header menu). Locators checked on the live app (rb 2.183.2) on 2026-12-15.
 *
 * Text is matched case-insensitively where Rainbow upper-cases it with CSS (category banners, section titles).
 */
public class ChannelsPage extends BasePage {

    private static final String UP = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOW = "abcdefghijklmnopqrstuvwxyz";

    // --- shell / feed
    private static final By NAV_CHANNELS =
        By.xpath("//button[contains(@class,'c-button--navigation')][contains(normalize-space(.),'Follow your channels')]");
    private static final By NAV_BUBBLES =
        By.xpath("//button[contains(@class,'c-button--navigation')][contains(normalize-space(.),'Collaborate with bubbles')]");
    private static final By DISCOVER_BUTTON = By.xpath("(//button[normalize-space()='Discover new channels'])[1]");
    private static final By BACK_TO_FEED = By.xpath("//button[normalize-space()='Back to my news feed']");
    private static final By EMPTY_STATE =
        By.xpath("//*[not(*)][contains(normalize-space(.),'not following a channel yet')]");
    private static final By FOLLOWED_NAMES = By.cssSelector(".channelFollowedCell__name");
    private static final By FILTER_INPUT = By.id("channelFollowed_Text_input");
    private static final By FILTER_NO_RESULTS =
        By.xpath("//div[contains(@class,'channelFollowed')]//*[not(*)][normalize-space()='No results found']");

    // --- discover dialog
    private static final By DIALOG = By.cssSelector("channelsexplore");
    private static final By SEARCH = By.id("channelsSearchInput");
    private static final By CARDS = By.cssSelector("channelsexplore channeldiscovercell");
    private static final By DIALOG_CLOSE = By.xpath("//channelsexplore//button[normalize-space()='Close']");
    private static final By DIALOG_X = By.cssSelector("channelsexplore button.c-button--icon[aria-label='Close']");
    private static final By SEARCH_NO_RESULTS =
        By.xpath("//channelsexplore//*[not(*)][normalize-space()='No results found']");
    private static final By CATEGORY_BANNER = By.cssSelector("channelsexplore .channelDiscover-responseHeader");
    private static final By CATEGORY_BACK = By.cssSelector("channelsexplore button.channelDiscoverBack");

    // --- open channel
    private static final By CHANNEL_NAME = By.cssSelector(".channelsHeader-name");
    private static final By CHANNEL_CREATED_BY = By.cssSelector(".channelsHeader-info");
    private static final By DETAILS_FOLLOW = By.cssSelector(".channelDetails-subscribeButton button");
    private static final By POSTS = By.cssSelector("channelitem");
    private static final By POST_DATES = By.xpath(
        "//channelitem//header//p[contains(@class,'c-sublabel')]/span[not(contains(@class,'u-visually-hidden'))][1]");
    private static final By OWN_REACTION_BUTTONS = By.xpath(
        "//channelitem//div[contains(@class,'channelItem__footer--like')]"
            + "//button[contains(@class,'channelItem__footer-reaction')]");
    private static final By HEADER_MENU = By.cssSelector("[id$='dropdown-channelsHeader-button--button']");
    private static final By NOTIFICATION_ITEM = By.cssSelector("rb-dropdown-item[icon^='notification']");
    // the clickable part inside the menu row (same inner div as the reaction picker's items)
    private static final By NOTIFICATION_CLICK = By.cssSelector("rb-dropdown-item[icon^='notification'] div.dropdown-item");

    public ChannelsPage(WebDriver driver) {
        super(driver);
    }

    // ------------------------------------------------------------------ feed

    /** Opens the Channels section. After a full reload Rainbow sometimes stays half-loaded: another section and back fixes it. */
    @Step("Open the Channels section")
    public ChannelsPage open() {
        dismissBlockingDialog(3);
        click(NAV_CHANNELS, "'Follow your channels' navigation button");
        if (isDisplayedNow(BACK_TO_FEED)) {
            click(BACK_TO_FEED, "'Back to my news feed' button");
        }
        if (!isVisibleWithin(DISCOVER_BUTTON, 10)) {
            click(NAV_BUBBLES, "'Bubbles' navigation button");
            click(NAV_CHANNELS, "'Follow your channels' navigation button");
        }
        visible(DISCOVER_BUTTON, "'Discover new channels' button");
        return this;
    }

    @Step("Reload the page and open the Channels section again")
    public ChannelsPage reload() {
        driver.navigate().refresh();
        visible(NAV_CHANNELS, "'Follow your channels' navigation button");
        dismissBlockingDialog(10); // the "Subscribe" dialog opens a few seconds after a reload and covers the menu
        return open();
    }

    /** Closes the <dialog> Rainbow opens over the page (Escape: it is closedby="any"); does nothing when none shows. */
    private void dismissBlockingDialog(long secondsToWait) {
        By dialog = By.cssSelector("dialog[open]");
        if (isVisibleWithin(dialog, secondsToWait)) {
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            isGone(dialog);
        }
    }

    @Step("Check the empty state ('not following a channel yet') is shown")
    public boolean isEmptyStateShown() {
        return isVisibleWithin(EMPTY_STATE, 5);
    }

    @Step("Check the empty state is gone")
    public boolean isEmptyStateGone() {
        return isGone(EMPTY_STATE);
    }

    @Step("Read the followed channels")
    public List<String> followedNames() {
        List<String> names = new ArrayList<>();
        for (WebElement e : driver.findElements(FOLLOWED_NAMES)) {
            names.add(e.getAttribute("textContent").trim());
        }
        return names;
    }

    /** Subscriber count shown under the channel's name in the followed list (updates live, unlike the Discover card). */
    public int listedSubscribers(String name) {
        By info = By.xpath("//div[contains(@class,'channelFollowedCell__info')][.//p[contains(@class,'channelFollowedCell__name')]"
            + "[normalize-space()='" + name + "']]");
        String text = visible(info, "List entry of '" + name + "'").getAttribute("textContent");
        return Integer.parseInt(text.replace(name, "").replaceAll("\\D+", ""));
    }

    @Step("Check the followed list shows {expected} subscribers for '{name}'")
    public boolean listedSubscribersBecame(String name, int expected) {
        return waitFor(() -> listedSubscribers(name) == expected, 15);
    }

    @Step("Check '{name}' is in the followed list")
    public boolean isListed(String name) {
        return waitFor(() -> followedNames().contains(name), 10);
    }

    /**
     * For setup: like {@link #isListed}, but when the list stays stale (Rainbow sometimes does not refresh it after a
     * follow) it opens the section again and looks once more.
     */
    @Step("Check '{name}' is in the followed list (refreshing the section once if needed)")
    public boolean isListedAfterRefresh(String name) {
        if (waitFor(() -> followedNames().contains(name), 8)) {
            return true;
        }
        open();
        return waitFor(() -> followedNames().contains(name), 8);
    }

    @Step("Check '{name}' left the followed list")
    public boolean isNotListed(String name) {
        return waitFor(() -> !followedNames().contains(name), 10);
    }

    @Step("Filter the followed list by '{text}'")
    public ChannelsPage filterList(String text) {
        if (!isVisibleWithin(FILTER_INPUT, 5)) {
            open(); // right after a follow the feed can be left half-loaded, without the list panel
        }
        typeLikeUser(visible(FILTER_INPUT, "Channel filter box"), text);
        return this;
    }

    @Step("Check the followed list says 'No results found'")
    public boolean isListNoResultsShown() {
        return isVisibleWithin(FILTER_NO_RESULTS, 10);
    }

    @Step("Open the followed channel '{name}'")
    public ChannelsPage openChannel(String name) {
        click(By.xpath("//p[contains(@class,'channelFollowedCell__name')][normalize-space()='" + name + "']"),
            "Followed channel '" + name + "'");
        visible(CHANNEL_NAME, "Channel header name");
        return this;
    }

    // ------------------------------------------------------------------ discover dialog

    @Step("Open the Discover new channels dialog")
    public ChannelsPage openDiscover() {
        if (!isVisibleWithin(DISCOVER_BUTTON, 5)) {
            open(); // the feed can stay half-loaded (no Discover button) after the last channel is unfollowed
        }
        click(DISCOVER_BUTTON, "'Discover new channels' button");
        visible(SEARCH, "Channel search box");
        return this;
    }

    @Step("Close the Discover dialog with the Close button")
    public ChannelsPage closeDiscover() {
        click(DIALOG_CLOSE, "Dialog 'Close' button");
        isGone(DIALOG);
        return this;
    }

    @Step("Close the Discover dialog with the X icon")
    public ChannelsPage closeDiscoverWithX() {
        click(DIALOG_X, "Dialog X icon");
        isGone(DIALOG);
        return this;
    }

    public boolean isDiscoverOpen() {
        return isVisibleWithin(DIALOG, 5);
    }

    /** True when the dialog shows a section title (case-insensitive: Rainbow upper-cases titles with CSS). */
    @Step("Check the dialog shows '{title}'")
    public boolean isSectionShown(String title) {
        return isVisibleWithin(By.xpath("//channelsexplore//*[not(*)][contains(translate(normalize-space(.),'"
            + UP + "','" + LOW + "'),'" + title.toLowerCase() + "')]"), 10);
    }

    @Step("Search for channel '{text}'")
    public ChannelsPage search(String text) {
        typeLikeUser(visible(SEARCH, "Channel search box"), text);
        return this;
    }

    @Step("Check a channel card named '{name}' is shown")
    public boolean hasCard(String name) {
        return isVisibleWithin(cardFor(name), 15);
    }

    @Step("Check the search says 'No results found'")
    public boolean isSearchNoResultsShown() {
        return isVisibleWithin(SEARCH_NO_RESULTS, 15);
    }

    public int cardCount() {
        return driver.findElements(CARDS).size();
    }

    public int subscribers(String name) {
        String text = readingThroughRerender(() -> text(
            By.xpath(cardPath(name) + "//*[contains(@class,'subscriberCount')]//p"), "Subscriber count of '" + name + "'"));
        return Integer.parseInt(text.replaceAll("\\D+", ""));
    }

    @Step("Check the subscriber count of '{name}' shows {expected}")
    public boolean subscribersBecame(String name, int expected) {
        return waitFor(() -> subscribers(name) == expected, 15);
    }

    public String cardButton(String name) {
        return readingThroughRerender(
            () -> text(By.xpath(cardPath(name) + "//rb-button//button"), "Follow button of '" + name + "'"));
    }

    /** A read can hit an element Rainbow just replaced: look it up again (up to 3 tries) before giving up. */
    private static <T> T readingThroughRerender(java.util.function.Supplier<T> read) {
        for (int attempt = 1; ; attempt++) {
            try {
                return read.get();
            } catch (StaleElementReferenceException e) {
                if (attempt == 3) {
                    throw e;
                }
            }
        }
    }

    @Step("Check the button of '{name}' reads '{label}'")
    public boolean cardButtonBecame(String name, String label) {
        return waitFor(() -> cardButton(name).equals(label), 15);
    }

    @Step("Click the Follow / Unfollow button of '{name}'")
    public ChannelsPage clickCardButton(String name) {
        click(By.xpath(cardPath(name) + "//rb-button//button"), "Follow button of '" + name + "'");
        return this;
    }

    @Step("Open the '{key}' category")
    public ChannelsPage openCategory(String key) {
        click(By.cssSelector("channelsexplore button.categoryButton.channel-color--" + key), "Category tile '" + key + "'");
        return this;
    }

    @Step("Check the category banner reads 'Category {key}'")
    public boolean categoryBannerIs(String key) {
        return waitFor(() -> text(CATEGORY_BANNER, "Category banner").equalsIgnoreCase("category " + key), 10);
    }

    @Step("Go back from the category")
    public ChannelsPage backFromCategory() {
        click(CATEGORY_BACK, "Category back arrow");
        return this;
    }

    public boolean isCategoriesViewShown(String key) {
        return isVisibleWithin(By.cssSelector("channelsexplore button.categoryButton.channel-color--" + key), 10);
    }

    /**
     * Clicks Follow on the card and waits for "Unfollow". The results can re-render just as the click lands and
     * swallow it, so the click is repeated (at most 3 times) while the button still says "Follow".
     */
    @Step("Follow '{name}' on its card")
    public boolean follow(String name) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (cardButton(name).equals("Unfollow")) {
                return true;
            }
            clickCardButton(name);
            if (waitFor(() -> cardButton(name).equals("Unfollow"), 6)) {
                return true;
            }
        }
        return false;
    }

    /** Follows 'name' found by search; the dialog stays open. */
    @Step("Search '{name}' and follow it")
    public ChannelsPage followFromDiscover(String name) {
        openDiscover().search(name);
        if (!hasCard(name)) {
            throw new IllegalStateException("Channel '" + name + "' was not found by search (was it deleted?)");
        }
        follow(name);
        return this;
    }

    // ------------------------------------------------------------------ open channel

    public String channelName() {
        return text(CHANNEL_NAME, "Channel header name");
    }

    @Step("Check the header line starts with 'Created by'")
    public boolean headerShowsCreator() {
        return waitFor(() -> text(CHANNEL_CREATED_BY, "Channel 'Created by' line").startsWith("Created by"), 10);
    }

    /** Waits until the details panel value for the label matches the regex (Rainbow fills the panel after the header). */
    @Step("Check the details panel '{label}' matches {regex}")
    public boolean detailMatches(String label, String regex) {
        return waitFor(() -> detail(label).matches(regex), 10);
    }

    /** Value from the details panel: label is "Created by", "Category", "subscribers" or "posts". */
    public String detail(String label) {
        return text(By.xpath("//span[contains(@class,'channelDetails-infos__category')][normalize-space()='" + label
            + "']/following-sibling::span[2]"), "Details panel '" + label + "'");
    }

    @Step("Check the details panel '{label}' shows {expected}")
    public boolean detailBecame(String label, int expected) {
        return waitFor(() -> Integer.parseInt(detail(label).replaceAll("\\D+", "")) == expected, 15);
    }

    public String detailsButton() {
        return text(DETAILS_FOLLOW, "Details panel follow button");
    }

    @Step("Click the Follow / Unfollow button in the details panel")
    public ChannelsPage clickDetailsButton() {
        click(DETAILS_FOLLOW, "Details panel follow button");
        return this;
    }

    @Step("Check the details button reads '{label}'")
    public boolean detailsButtonBecame(String label) {
        return waitFor(() -> detailsButton().equals(label), 15);
    }

    @Step("Count the loaded posts")
    public int postCount() {
        visible(POSTS, "First post");
        return driver.findElements(POSTS).size();
    }

    public List<String> postDates() {
        visible(POST_DATES, "First post date");
        List<String> dates = new ArrayList<>();
        for (WebElement e : driver.findElements(POST_DATES)) {
            dates.add(e.getText().trim());
        }
        return dates;
    }

    // ------------------------------------------------------------------ reactions

    @Step("Open the reaction picker of post {post}")
    public ChannelsPage openPicker(int post) {
        click(By.xpath(postPath(post) + "//div[contains(@class,'channelItem__footer-add-reaction')]"),
            "'Add reaction' button of post " + post);
        return this;
    }

    public int pickerSize(int post) {
        By items = By.xpath(postPath(post) + "//rb-dropdown-item//div[@class='dropdown-item']");
        visible(items, "Reaction picker");
        return driver.findElements(items).size();
    }

    /** The picker must be open. emoji is the character shown in it, e.g. "❤" for Love. */
    @Step("Choose reaction {emoji} on post {post}")
    public ChannelsPage chooseReaction(int post, String emoji) {
        click(By.xpath(postPath(post) + "//rb-dropdown-item//div[@class='dropdown-item'][contains(.,'" + emoji + "')]"),
            "Reaction " + emoji + " in the picker");
        return this;
    }

    /** Opens the picker and chooses; if the picker did not open (the post re-rendered under the click), tries once more. */
    @Step("React to post {post} with {emoji}")
    public ChannelsPage react(int post, String emoji) {
        try {
            return openPicker(post).chooseReaction(post, emoji);
        } catch (TimeoutException e) {
            return openPicker(post).chooseReaction(post, emoji);
        }
    }

    /** The label of User A's own reaction on the post ("Love"), or "" when there is none. */
    public String ownReaction(int post) {
        By label = By.xpath(postPath(post) + "//div[contains(@class,'channelItem__footer--like')]"
            + "//button[contains(@class,'channelItem__footer-reaction')]//span[contains(@class,'like-label')]");
        List<WebElement> found = driver.findElements(label);
        return found.isEmpty() ? "" : found.get(0).getText().trim();
    }

    @Step("Check the own reaction of post {post} is '{label}'")
    public boolean ownReactionBecame(int post, String label) {
        return waitFor(() -> ownReaction(post).equals(label), 15);
    }

    /** Number on the chip for a reaction kind ("love", "bravo"); 0 when the chip is not there. */
    public int chipCount(int post, String kind) {
        By chip = By.xpath(postPath(post) + "//button[contains(@class,'channelItem__footer-reaction--counter')]"
            + "[.//span[contains(.,\"Display '" + kind + "' reactions\")]]");
        List<WebElement> found = driver.findElements(chip);
        if (found.isEmpty()) {
            return 0;
        }
        String digits = found.get(0).getAttribute("textContent").replaceAll("\\D+", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    @Step("Check the '{kind}' chip of post {post} shows {expected}")
    public boolean chipCountBecame(int post, String kind, int expected) {
        return waitFor(() -> chipCount(post, kind) == expected, 15);
    }

    @Step("Remove own reaction from post {post}")
    public ChannelsPage removeOwnReaction(int post) {
        click(By.xpath(postPath(post) + "//div[contains(@class,'channelItem__footer--like')]"
            + "//button[contains(@class,'channelItem__footer-reaction') and not(contains(@class,'counter'))]"),
            "Own reaction button of post " + post);
        return this;
    }

    public boolean hasAddReactionButton(int post) {
        return isVisibleWithin(By.xpath(postPath(post) + "//div[contains(@class,'channelItem__footer-add-reaction')]"), 10);
    }

    // ------------------------------------------------------------------ header menu

    @Step("Open the channel's ⋮ menu")
    public ChannelsPage openHeaderMenu() {
        click(HEADER_MENU, "Channel ⋮ menu");
        return this;
    }

    public String notificationItem() {
        return text(NOTIFICATION_ITEM, "Notification menu item");
    }

    /** Reopens the menu until its notification item reads {@code expected} (the text changes a moment after the click). */
    @Step("Check the notification menu item reads '{expected}'")
    public boolean notificationItemBecame(String expected) {
        return waitFor(() -> {
            if (!isDisplayedNow(NOTIFICATION_ITEM)) {
                openHeaderMenu();
            }
            if (notificationItem().equals(expected)) {
                return true;
            }
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            return false;
        }, 20);
    }

    @Step("Click the notification menu item")
    public ChannelsPage clickNotificationItem() {
        click(NOTIFICATION_CLICK, "Notification menu item");
        return this;
    }

    // ------------------------------------------------------------------ cleanup (never throws)

    /** Test teardown: remove own reactions, switch notifications on, unfollow everything. Errors are only logged. */
    public void cleanUpQuietly() {
        try {
            if (isDisplayedNow(DIALOG)) { // a test may end with the Discover dialog open; it blocks the navigation
                click(DIALOG_CLOSE, "Dialog 'Close' button");
                isGone(DIALOG);
            }
            open();
            for (String name : followedNames()) {
                openChannel(name);
                removeAllOwnReactions();
                if (openHeaderMenu().notificationItem().startsWith("Turn on")) {
                    clickNotificationItem();
                } else {
                    driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
                }
                open();
            }
            unfollowAll();
        } catch (RuntimeException e) {
            System.err.println("Channel cleanup failed: " + e.getMessage());
        }
    }

    private void removeAllOwnReactions() {
        // each click re-renders the post, so look the buttons up again every time
        for (int i = 0; i < 50; i++) {
            List<WebElement> own = ownReactionButtons();
            if (own.isEmpty()) {
                return;
            }
            int before = own.size();
            try {
                own.get(0).click();
            } catch (StaleElementReferenceException e) {
                continue; // the post re-rendered under us: look the buttons up again
            }
            waitFor(() -> ownReactionButtons().size() < before, 10);
        }
    }

    /** User A's own "Remove your reaction" buttons (the chips with counts share the class, so they are left out). */
    private List<WebElement> ownReactionButtons() {
        List<WebElement> own = new ArrayList<>(driver.findElements(OWN_REACTION_BUTTONS));
        own.removeIf(e -> e.getAttribute("class").contains("counter"));
        return own;
    }

    @Step("Unfollow every followed channel")
    public void unfollowAll() {
        for (String name : followedNames()) {
            openDiscover().search(name);
            if (hasCard(name) && cardButton(name).equals("Unfollow")) {
                clickCardButton(name);
                cardButtonBecame(name, "Follow");
            }
            closeDiscover();
        }
    }

    // ------------------------------------------------------------------ helpers

    private static String cardPath(String name) {
        return "//channelsexplore//channeldiscovercell[.//h4//button[normalize-space()='" + name + "']]";
    }

    private static By cardFor(String name) {
        return By.xpath(cardPath(name));
    }

    private static String postPath(int post) {
        return "(//channelitem)[" + (post + 1) + "]";
    }

    /**
     * Typed with the W3C Actions API (real pointer click + keyboard): like the member search in the bubble
     * project, WebElement.sendKeys/clear may not make Rainbow send its search request.
     */
    private void typeLikeUser(WebElement field, String text) {
        new Actions(driver).moveToElement(field).click().pause(Duration.ofMillis(300))
            .sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE)
            .sendKeys(text)
            .perform();
    }

    /** Polls until the condition is true (errors while polling count as "not yet"); false after the timeout. */
    private boolean waitFor(BooleanSupplier condition, long seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).ignoring(RuntimeException.class)
                .until(d -> condition.getAsBoolean());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
