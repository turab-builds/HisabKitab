# Java API

Run from this folder with `mvn spring-boot:run`. The API listens on port 8080 and stores CSV files in this folder's `data/` directory.

The original console classes are preserved in the repository's `original-java/` folder. This API is a small web adapter with parameter-based methods; the original console classes depend on `Scanner` and terminal output, so they are not called directly by HTTP requests.
