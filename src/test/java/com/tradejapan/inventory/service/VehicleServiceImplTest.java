package com.tradejapan.inventory.service;

import com.tradejapan.inventory.model.Vehicle;
import com.tradejapan.inventory.model.VehicleImage;
import com.tradejapan.inventory.repository.FeatureRepository;
import com.tradejapan.inventory.repository.MakeRepository;
import com.tradejapan.inventory.repository.ModelRepository;
import com.tradejapan.inventory.repository.SavedVehicleRepository;
import com.tradejapan.inventory.repository.VehicleImageRepository;
import com.tradejapan.inventory.repository.VehicleRepository;
import com.tradejapan.users.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VehicleServiceImplTest {

    @Test
    void addImagesAssignsSequentialSortOrderAndFirstMainFlag() {
        VehicleRepository vehicleRepository = mock(VehicleRepository.class);
        VehicleServiceImpl service = new VehicleServiceImpl(
                vehicleRepository,
                mock(ModelRepository.class),
                mock(MakeRepository.class),
                mock(FeatureRepository.class),
                mock(VehicleImageRepository.class),
                mock(UserRepository.class),
                null
        );

        Vehicle v = new Vehicle();
        v.setVehicleId(1);
        when(vehicleRepository.findById(1)).thenReturn(Optional.of(v));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));

        service.addImages(1, List.of("/uploads/vehicles/a.jpg", "/uploads/vehicles/b.jpg"));
        assertEquals(2, v.getImages().size());
        VehicleImage first = v.getImages().get(0);
        VehicleImage second = v.getImages().get(1);
        assertTrue(first.getIsMain());
        assertEquals(1, first.getSortOrder());
        assertFalse(second.getIsMain());
        assertEquals(2, second.getSortOrder());

        service.addImages(1, List.of("/uploads/vehicles/c.jpg"));
        assertEquals(3, v.getImages().size());
        assertFalse(v.getImages().get(2).getIsMain());
        assertEquals(3, v.getImages().get(2).getSortOrder());
    }
}
