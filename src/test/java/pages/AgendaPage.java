package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class AgendaPage {

    private final Page page;
    private final Locator gorevInput;
    private final Locator gorevEkleButonu;
    private final Locator gorevListesi;

    public AgendaPage(Page page) {
        this.page = page;
        this.gorevInput = page.getByPlaceholder("Yeni görev ekle...");
        this.gorevEkleButonu = page.locator(".tasks-section form.inline-add button");
        this.gorevListesi = page.locator(".task-list");
    }

    public void sayfaninYuklenmesiniBekle() {
        page.getByText("Yapılacaklar").waitFor();
    }

    public void gorevEkle(String gorevMetni) {
        gorevInput.fill(gorevMetni);
        gorevEkleButonu.click();
    }

    public boolean gorevListedeGorunuyorMu(String gorevMetni) {
        Locator gorev = gorevListesi.getByText(gorevMetni);
        gorev.waitFor();
        return gorev.isVisible();
    }

    public int gorevSayisiniGetir() {
        return gorevListesi.locator("li").count();
    }

    public void goreviTamamla(String gorevMetni) {
        Locator gorevSatiri = gorevListesi.locator("li", new Locator.LocatorOptions().setHasText(gorevMetni));
        gorevSatiri.locator("button.task-check").click();
    }

    public boolean gorevTamamlandiMi(String gorevMetni) {
        Locator gorevMetniAlani = gorevListesi
                .locator("li", new Locator.LocatorOptions().setHasText(gorevMetni))
                .locator("span");
        gorevMetniAlani.waitFor();
        String cizgiStili = gorevMetniAlani.evaluate("el => getComputedStyle(el).textDecorationLine").toString();
        return cizgiStili.contains("line-through");
    }

    public void suBardaginaTikla(int bardakIndex) {
        Locator suBolumu = page.locator("section.agenda-section", new Page.LocatorOptions().setHasText("İçilen su"));
        suBolumu.locator("button").nth(bardakIndex).click();
    }

    public String suSayaciniGetir() {
        Locator suBolumu = page.locator("section.agenda-section", new Page.LocatorOptions().setHasText("İçilen su"));
        return suBolumu.getByText("bardak").textContent().trim();
    }

    public void gorevSil(String gorevMetni) {
        Locator gorevSatiri = gorevListesi.locator("li", new Locator.LocatorOptions().setHasText(gorevMetni));
        gorevSatiri.locator("button.delete-mini").click();
    }

    public void cikisYap() {
        page.locator("header.topbar button").last().click();
    }
}