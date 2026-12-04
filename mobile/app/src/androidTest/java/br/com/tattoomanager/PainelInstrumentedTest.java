package br.com.tattoomanager;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class PainelInstrumentedTest {
    @Test
    public void apenasCartaoClientesAbreTabela() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            for (int texto : new int[]{R.string.today_schedule, R.string.low_stock,
                    R.string.monthly_revenue, R.string.next_appointment}) {
                onView(withText(texto)).perform(click());
                onView(withId(R.id.cardClients)).check(matches(isDisplayed()));
            }

            onView(withId(R.id.cardClients)).perform(click());
            onView(withId(R.id.buttonNewClient)).check(matches(isDisplayed()));
            onView(withId(R.id.buttonBack)).perform(click());
            onView(withId(R.id.cardClients)).check(matches(isDisplayed()));
        }
    }
}
