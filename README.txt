Soviet Cars - Fabric 1.21.11
12 деталізованих машин: ВАЗ-2106, ВАЗ-2101, Москвич-412, ГАЗ-24 Волга, ЗАЗ-968 Запорожець, ВАЗ-2108,
УАЗ-469, УАЗ-452 Буханка, ПАЗ-672 (автобус), ГАЗ-66, ЗІЛ-130, КамАЗ-5511.
Ключ запалювання, звук двигуна, кермо що крутиться, миттєвий поворот.

ЯК ЗІБРАТИ ДЖАР:
1. Розпакуй цей zip (Extract to).
2. На github.com створи НОВИЙ репозиторій, наприклад sovietcars.
3. "uploading an existing file" -> перетягни вміст папки (Ctrl+A у папці).
4. Файл збірки додай вручну (папка .github не завжди перетягується):
   Add file -> Create new file -> ім'я: .github/workflows/build.yml
   Встав вміст build.yml з папки .github/workflows.
5. Commit changes. Actions -> зелена галочка -> Artifacts -> SovietCars-jar.
6. З архіву візьми sovietcars-1.0.0.jar (не sources) у папку mods + Fabric API.

При першому вході у світ у інвентарі з'являється книга «Радянські авто» з поясненням усіх машин і керування.

В ІГРІ (творчий режим): усі машини і ключ у вкладці "Інструменти".
Команди: /give @s sovietcars:vaz_key
         /give @s sovietcars:car_vaz2106  (також car_vaz2101, car_moskvich412, car_volga24, car_zaz968,
         car_vaz2108, car_uaz469, car_uaz452, car_paz672, car_gaz66, car_zil130, car_kamaz5511)
ПКМ по землі - поставити машину. Підійди, ПКМ ключем - сісти. ПКМ ключем ще раз - завести двигун.
W/S газ і назад, A/D поворот, Пробіл гальмо, Shift - вийти. Shift+ПКМ ключем біля машини - забрати.

Якщо машина їде задом наперед: у VehicleManager.java постав MODEL_YAW_OFFSET = 180.0f
