package hu.pte.mik.prog5.demo.config;

import hu.pte.mik.prog5.demo.entity.Product;
import hu.pte.mik.prog5.demo.entity.Stock;
import hu.pte.mik.prog5.demo.entity.User;
import hu.pte.mik.prog5.demo.entity.Warehouse;
import hu.pte.mik.prog5.demo.repository.ProductRepository;
import hu.pte.mik.prog5.demo.repository.StockRepository;
import hu.pte.mik.prog5.demo.repository.WarehouseRepository;
import hu.pte.mik.prog5.demo.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockRepository stockRepository;

    public DataInitializer(UserService userService,
                           ProductRepository productRepository,
                           WarehouseRepository warehouseRepository,
                           StockRepository stockRepository) {
        this.userService = userService;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.stockRepository = stockRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        if (userService.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("adminpass");
            admin.setRole("ADMIN");
            userService.registerUser(admin);
            System.out.println("--> Admin felhasználó létrehozva: admin / adminpass");
        }

        if (userService.findByUsername("user") == null) {
            User user = new User();
            user.setUsername("user");
            user.setPassword("userpass");
            user.setRole("USER");
            userService.registerUser(user);
            System.out.println("--> Teszt felhasználó létrehozva: user / userpass");
        }


        if (warehouseRepository.count() == 0) {
            Warehouse wh1 = new Warehouse(null, "Központi Raktár", "1111 Budapest, Fő utca 1.", "+36-1-123-4567");
            Warehouse wh2 = new Warehouse(null, "Pécsi Kirendeltség", "7622 Pécs, Rákóczi út 10.", "+36-72-987-6543");

            warehouseRepository.save(wh1);
            warehouseRepository.save(wh2);
            System.out.println("--> Raktárak létrehozva.");

            Product p1 = new Product(null, "Keraflex S1", "Rugalmas csemperagasztó", "Ragasztó", "Beltér/Kültér", "https://cdn.mapei.com/images/default-source/products-images/keraflex-s1.jpg");
            Product p2 = new Product(null, "Ultracolor Plus", "Penészedésgátló fugázó", "Fuga", "Fürdőszoba", "https://cdn.mapei.com/images/default-source/products-images/ultracolor-plus.jpg");
            Product p3 = new Product(null, "Planitop Fast 330", "Gyorskötő kiegyenlítő habarcs", "Habarcs", "Fal/Padló", "https://cdn.mapei.com/images/default-source/products-images/planitop-fast-330.jpg");

            productRepository.save(p1);
            productRepository.save(p2);
            productRepository.save(p3);
            System.out.println("--> Termékek létrehozva.");

            stockRepository.save(new Stock(null, p1, wh1, 100));

            stockRepository.save(new Stock(null, p1, wh2, 20));

            stockRepository.save(new Stock(null, p2, wh1, 50));

            stockRepository.save(new Stock(null, p3, wh2, 10));

            System.out.println("--> Kezdő készletek feltöltve.");
        }
    }
}