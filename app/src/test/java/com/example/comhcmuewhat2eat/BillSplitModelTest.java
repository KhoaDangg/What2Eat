package com.example.comhcmuewhat2eat;

import static org.junit.Assert.assertEquals;

import com.example.comhcmuewhat2eat.model.BillSplitModel;
import org.junit.Test;

public class BillSplitModelTest {

    @Test
    public void calculatesTipTotalAndPerPersonCorrectly() {
        BillSplitModel model = new BillSplitModel();
        model.setBillAmount(300000);
        model.setTipPercent(10);
        model.setPeopleCount(3);

        assertEquals(30000.0, model.getTipAmount(), 0.01);
        assertEquals(330000.0, model.getTotalAmount(), 0.01);
        assertEquals(110000.0, model.getPerPersonAmount(), 0.01);
    }

    @Test
    public void roundsPerPersonUpToNearestThousandWhenEnabled() {
        BillSplitModel model = new BillSplitModel();
        model.setBillAmount(100000);
        model.setTipPercent(0);
        model.setPeopleCount(3);

        assertEquals(33333.33, model.getPerPersonAmount(), 0.1);

        model.setRoundToThousand(true);
        assertEquals(34000.0, model.getPerPersonAmount(), 0.01);
    }

    @Test
    public void clampsNegativeInputsAndZeroPeople() {
        BillSplitModel model = new BillSplitModel();
        model.setBillAmount(-50000);
        model.setTipPercent(-15);
        model.setPeopleCount(0);
        model.setRoundToThousand(true);

        assertEquals(0.0, model.getTipAmount(), 0.01);
        assertEquals(0.0, model.getTotalAmount(), 0.01);
        assertEquals(0.0, model.getPerPersonAmount(), 0.01);
    }
}
