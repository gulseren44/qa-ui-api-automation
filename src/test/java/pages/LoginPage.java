package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage {

    private final Page page;
    private final Locator emailInput;
    private final Locator passwordInput;
    private final Locator loginButton;

    public LoginPage(Page page) {
        this.page = page;
        this.emailInput = page.getByPlaceholder("sen@ornek.com");
        this.passwordInput = page.getByPlaceholder("En az 6 karakter");
        this.loginButton = page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Giriş Yap")
        );
    }

    public void sayfayiAc(String url) {
        page.navigate(url);
    }

    public void girisYap(String eposta, String sifre) {
        emailInput.fill(eposta);
        passwordInput.fill(sifre);
        loginButton.click();
    }

    public boolean hataMesajiGorunuyorMu(String beklenenMesaj) {
        Locator hataMesaji = page.getByText(beklenenMesaj);
        hataMesaji.waitFor();
        return hataMesaji.isVisible();
    }

    public boolean girisEkraniGorunuyorMu() {
        Locator baslik = page.getByText("Tekrar hoş geldin");
        baslik.waitFor();
        return baslik.isVisible();
    }
}