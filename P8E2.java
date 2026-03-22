import java.util.*;

interface IInternalDeliveryService {
    void deliverOrder(String orderId);
    String getDeliveryStatus(String orderId);
    double calculateCost(String orderId);
}

class InternalDeliveryService implements IInternalDeliveryService {

    @Override
    public void deliverOrder(String orderId) {
        System.out.println("[Internal] Delivering order: " + orderId);
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        return "[Internal] Order " + orderId + " delivered";
    }

    @Override
    public double calculateCost(String orderId) {
        return 10.0;
    }
}

class ExternalLogisticsServiceA {
    public void shipItem(int itemId) {
        System.out.println("[ServiceA] Shipping item: " + itemId);
    }

    public String trackShipment(int shipmentId) {
        return "[ServiceA] Shipment " + shipmentId + " in transit";
    }

    public double getPrice(int id) {
        return 15.5;
    }
}

class ExternalLogisticsServiceB {
    public void sendPackage(String info) {
        System.out.println("[ServiceB] Sending package: " + info);
    }

    public String checkPackageStatus(String code) {
        return "[ServiceB] Package " + code + " delivered";
    }

    public double calculateFee(String code) {
        return 20.0;
    }
}

class ExternalLogisticsServiceC {
    public void dispatch(String order) {
        System.out.println("[ServiceC] Dispatching: " + order);
    }

    public String status(String order) {
        return "[ServiceC] Status for " + order + ": processing";
    }

    public double price() {
        return 25.0;
    }
}

class LogisticsAdapterA implements IInternalDeliveryService {
    private ExternalLogisticsServiceA service = new ExternalLogisticsServiceA();

    @Override
    public void deliverOrder(String orderId) {
        try {
            int id = Integer.parseInt(orderId);
            service.shipItem(id);
        } catch (Exception e) {
            System.out.println("[AdapterA ERROR] " + e.getMessage());
        }
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        try {
            return service.trackShipment(Integer.parseInt(orderId));
        } catch (Exception e) {
            return "[AdapterA ERROR]";
        }
    }

    @Override
    public double calculateCost(String orderId) {
        return service.getPrice(Integer.parseInt(orderId));
    }
}

class LogisticsAdapterB implements IInternalDeliveryService {
    private ExternalLogisticsServiceB service = new ExternalLogisticsServiceB();

    @Override
    public void deliverOrder(String orderId) {
        service.sendPackage(orderId);
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        return service.checkPackageStatus(orderId);
    }

    @Override
    public double calculateCost(String orderId) {
        return service.calculateFee(orderId);
    }
}

class LogisticsAdapterC implements IInternalDeliveryService {
    private ExternalLogisticsServiceC service = new ExternalLogisticsServiceC();

    @Override
    public void deliverOrder(String orderId) {
        service.dispatch(orderId);
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        return service.status(orderId);
    }

    @Override
    public double calculateCost(String orderId) {
        return service.price();
    }
}

class DeliveryServiceFactory {
    public static IInternalDeliveryService getService(String type) {
        switch (type.toLowerCase()) {
            case "internal":
                return new InternalDeliveryService();
            case "a":
                return new LogisticsAdapterA();
            case "b":
                return new LogisticsAdapterB();
            case "c":
                return new LogisticsAdapterC();
            default:
                throw new IllegalArgumentException("Unknown service type");
        }
    }
}

public class P8E2 {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Choose delivery service: internal / A / B / C");
        String type = scanner.next();

        IInternalDeliveryService service =
                DeliveryServiceFactory.getService(type);

        System.out.println("Enter order ID:");
        String orderId = scanner.next();

        service.deliverOrder(orderId);

        System.out.println(service.getDeliveryStatus(orderId));

        System.out.println("Cost: " + service.calculateCost(orderId));
    }
}