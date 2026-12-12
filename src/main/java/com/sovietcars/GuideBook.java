package com.sovietcars;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Книга-посібник про машини. Видається один раз при першому вході у світ. */
public class GuideBook {
    private static final String[] PAGES = {
            "§l§6РАДЯНСЬКІ АВТО§r\n\nУ моді 12 машин:\nВАЗ-2106, ВАЗ-2101, Москвич-412, Волга, Запорожець, ВАЗ-2108, УАЗ-469, Буханка, ПАЗ, ГАЗ-66, ЗІЛ-130 і КамАЗ.",
            "§l§6Ключ і керування§r\n\n§0ПКМ ключем§r біля машини - сісти.\n§0ПКМ ключем ще раз§r - завести двигун.\n\nW - газ, S - назад\nA/D - поворот\nПробіл - гальмо\nShift - вийти",
            "§l§6Поставити і забрати§r\n\nПредмет машини: ПКМ по землі - вона з'явиться.\n\nЗабрати назад: Shift + ПКМ ключем біля машини.\n\nУ творчому режимі все лежить у вкладці «Інструменти».",
            "§l§6Легкові (1)§r\n\n§0ВАЗ-2106§r - класична «шістка», ~70 км/год.\n§0ВАЗ-2101§r - «копійка», червона, трохи повільніша.\n§0Москвич-412§r - блакитний, спокійний хід.",
            "§l§6Легкові (2)§r\n\n§0Волга ГАЗ-24§r - велика чорна, найкомфортніша.\n§0Запорожець ЗАЗ-968§r - маленький, жовтий, мотор ззаду.\n§0ВАЗ-2108§r - помаранчевий, найшвидший.",
            "§l§6Позашляховики§r\n\n§0УАЗ-469§r - військовий джип з тентом і запаскою.\n§0УАЗ-452 «Буханка»§r - фургон: водій, пасажир і лавка ззаду.",
            "§l§6Автобус і ГАЗ-66§r\n\n§0ПАЗ-672§r - автобус із рядами сидінь, повільний і важкий.\n§0ГАЗ-66§r - армійська вантажівка з тентом.",
            "§l§6Вантажівки§r\n\n§0ЗІЛ-130§r - синя вантажівка з дерев'яним кузовом.\n§0КамАЗ-5511§r - помаранчевий самоскид, три осі, найважчий.",
            "§l§6Поради§r\n\nМашини не їздять у воді й по сходах. Невисокі плити і півблоки машина долає.\n\nУдар об стіну зупиняє машину.\n\nПриємної дороги!"
    };

    public static ItemStack create() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        List<RawFilteredPair<Text>> pages = new ArrayList<>();
        for (String page : PAGES) {
            pages.add(RawFilteredPair.of(Text.literal(page)));
        }
        book.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, new WrittenBookContentComponent(
                RawFilteredPair.of("Радянські авто"), "Soviet Cars", 0, pages, true));
        return book;
    }
}
