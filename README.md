### Для запуска программы

```bash
export $(grep -v '^#' .env | xargs) 
mvn spring-boot:run
 ```

## API KEY = 9ef720ee17b2f600300c4565d8f8c7c0 (на самом это не должно писаться)

1. Написать сервис (проект) обмен валют Kzt, usd, eu
- Апи по получению текущих курсов 
Get usd
- апи по кревератции одной валюты в другую 
Get 10 usd, kzt. result 3600kzt
