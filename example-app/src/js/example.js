import { YandexAds } from '@quenary/capacitor-yandex-ads';

window.testEcho = () => {
    const inputValue = document.getElementById("echoInput").value;
    YandexAds.echo({ value: inputValue })
}
