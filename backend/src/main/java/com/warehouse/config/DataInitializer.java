package com.warehouse.config;

import com.warehouse.entity.Inventory;
import com.warehouse.entity.OutboundOrder;
import com.warehouse.entity.ShelfLocation;
import com.warehouse.repository.InventoryRepository;
import com.warehouse.repository.OutboundOrderRepository;
import com.warehouse.repository.ShelfLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ShelfLocationRepository shelfLocationRepository;
    private final InventoryRepository inventoryRepository;
    private final OutboundOrderRepository outboundOrderRepository;

    @Override
    public void run(String... args) {
        if (shelfLocationRepository.count() == 0) {
            initializeLocations();
        }
        if (inventoryRepository.count() == 0) {
            initializeInventory();
        }
        if (outboundOrderRepository.count() == 0) {
            initializeOutboundOrders();
        }
    }

    private void initializeLocations() {
        String[] zones = {"A", "B", "C", "D"};
        for (String zone : zones) {
            for (int row = 1; row <= 3; row++) {
                for (int col = 1; col <= 4; col++) {
                    for (int level = 1; level <= 3; level++) {
                        ShelfLocation location = new ShelfLocation();
                        location.setCode(zone + "-" + row + "-" + col + "-" + level);
                        location.setZone(zone);
                        location.setRowNum(row);
                        location.setColNum(col);
                        location.setLevel(level);
                        location.setMaxCapacity(100);
                        location.setCurrentCapacity(0);
                        location.setIsOccupied(false);
                        shelfLocationRepository.save(location);
                    }
                }
            }
        }
    }

    private void initializeInventory() {
        ShelfLocation loc1 = shelfLocationRepository.findByCode("A-1-1-1").orElse(null);
        ShelfLocation loc2 = shelfLocationRepository.findByCode("A-1-2-1").orElse(null);
        ShelfLocation loc3 = shelfLocationRepository.findByCode("B-1-1-1").orElse(null);

        if (loc1 != null) {
            Inventory inv1 = new Inventory();
            inv1.setSku("ENG-001");
            inv1.setName("发动机总成");
            inv1.setBrand("丰田");
            inv1.setModel("2AZ-FE");
            inv1.setCategory("发动机");
            inv1.setQuantity(10);
            inv1.setPrice(new BigDecimal("8500.00"));
            inv1.setUnit("台");
            inv1.setShelfLocation(loc1);
            inventoryRepository.save(inv1);

            loc1.setCurrentCapacity(10);
            loc1.setIsOccupied(true);
            loc1.setCategory("发动机");
            shelfLocationRepository.save(loc1);
        }

        if (loc2 != null) {
            Inventory inv2 = new Inventory();
            inv2.setSku("BRK-001");
            inv2.setName("刹车片套装");
            inv2.setBrand("博世");
            inv2.setModel("BP1234");
            inv2.setCategory("制动系统");
            inv2.setQuantity(50);
            inv2.setPrice(new BigDecimal("280.00"));
            inv2.setUnit("套");
            inv2.setShelfLocation(loc2);
            inventoryRepository.save(inv2);

            loc2.setCurrentCapacity(50);
            loc2.setIsOccupied(true);
            loc2.setCategory("制动系统");
            shelfLocationRepository.save(loc2);
        }

        if (loc3 != null) {
            Inventory inv3 = new Inventory();
            inv3.setSku("FLT-001");
            inv3.setName("空气滤清器");
            inv3.setBrand("曼牌");
            inv3.setModel("C28004");
            inv3.setCategory("滤清器");
            inv3.setQuantity(80);
            inv3.setPrice(new BigDecimal("65.00"));
            inv3.setUnit("个");
            inv3.setShelfLocation(loc3);
            inventoryRepository.save(inv3);

            loc3.setCurrentCapacity(80);
            loc3.setIsOccupied(true);
            loc3.setCategory("滤清器");
            shelfLocationRepository.save(loc3);
        }

        Inventory inv4 = new Inventory();
        inv4.setSku("SUS-001");
        inv4.setName("减震器");
        inv4.setBrand("KYB");
        inv4.setModel("334320");
        inv4.setCategory("悬挂系统");
        inv4.setQuantity(30);
        inv4.setPrice(new BigDecimal("450.00"));
        inv4.setUnit("根");
        inventoryRepository.save(inv4);

        Inventory inv5 = new Inventory();
        inv5.setSku("SPK-001");
        inv5.setName("火花塞");
        inv5.setBrand("NGK");
        inv5.setModel("ILZFR6D11");
        inv5.setCategory("点火系统");
        inv5.setQuantity(100);
        inv5.setPrice(new BigDecimal("89.00"));
        inv5.setUnit("支");
        inventoryRepository.save(inv5);

        Inventory inv6 = new Inventory();
        inv6.setSku("FLT-002");
        inv6.setName("机油滤清器");
        inv6.setBrand("曼牌");
        inv6.setModel("HU816X");
        inv6.setCategory("滤清器");
        inv6.setQuantity(60);
        inv6.setPrice(new BigDecimal("75.00"));
        inv6.setUnit("个");
        inventoryRepository.save(inv6);

        Inventory inv7 = new Inventory();
        inv7.setSku("BRK-002");
        inv7.setName("刹车盘");
        inv7.setBrand("布雷博");
        inv7.setModel("09.A457.11");
        inv7.setCategory("制动系统");
        inv7.setQuantity(25);
        inv7.setPrice(new BigDecimal("580.00"));
        inv7.setUnit("对");
        inventoryRepository.save(inv7);
    }

    private void initializeOutboundOrders() {
        Random random = new Random();
        String[] customers = {"张师傅汽修", "李记车行", "汽车之家维修中心", "老王汽配", "顺通车行", "快捷汽车服务"};
        
        String[][] hotItems = {
            {"FLT-001", "空气滤清器", "滤清器"},
            {"BRK-001", "刹车片套装", "制动系统"},
            {"SPK-001", "火花塞", "点火系统"},
            {"FLT-002", "机油滤清器", "滤清器"},
            {"BRK-002", "刹车盘", "制动系统"}
        };

        int orderNum = 1;
        LocalDateTime baseDate = LocalDateTime.now().minusDays(30);

        for (String[] item : hotItems) {
            int orderCount = 5 + random.nextInt(10);
            for (int i = 0; i < orderCount; i++) {
                OutboundOrder order = new OutboundOrder();
                order.setOrderNo("OUT" + String.format("%06d", orderNum++));
                order.setSku(item[0]);
                order.setName(item[1]);
                order.setCategory(item[2]);
                order.setQuantity(2 + random.nextInt(10));
                order.setCustomerName(customers[random.nextInt(customers.length)]);
                order.setCreatedAt(baseDate.plusDays(random.nextInt(30)));
                outboundOrderRepository.save(order);
            }
        }

        OutboundOrder extraOrder1 = new OutboundOrder();
        extraOrder1.setOrderNo("OUT000001");
        extraOrder1.setSku("SPK-001");
        extraOrder1.setName("火花塞");
        extraOrder1.setCategory("点火系统");
        extraOrder1.setQuantity(20);
        extraOrder1.setCustomerName("汽车之家维修中心");
        extraOrder1.setCreatedAt(LocalDateTime.now().minusDays(5));
        outboundOrderRepository.save(extraOrder1);

        OutboundOrder extraOrder2 = new OutboundOrder();
        extraOrder2.setOrderNo("OUT000002");
        extraOrder2.setSku("FLT-002");
        extraOrder2.setName("机油滤清器");
        extraOrder2.setCategory("滤清器");
        extraOrder2.setQuantity(15);
        extraOrder2.setCustomerName("快捷汽车服务");
        extraOrder2.setCreatedAt(LocalDateTime.now().minusDays(3));
        outboundOrderRepository.save(extraOrder2);
    }
}
