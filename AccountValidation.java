package javaTesting;

import java.util.ArrayList;
import java.util.List;

import com.temenos.t24.api.hook.system.Enquiry;
import com.temenos.t24.api.complex.eb.enquiryhook.EnquiryContext;
import com.temenos.t24.api.complex.eb.enquiryhook.FilterCriteria;
import com.temenos.t24.api.system.DataAccess;
import com.temenos.api.TStructure;

public class AccountValidation extends Enquiry {

    @Override
    public List<String> setIds(List<FilterCriteria> criteria, EnquiryContext context) {

        try {
            // 🔥 GET RAW INPUT
            String input = null;

            if (criteria != null && !criteria.isEmpty()) {
                input = criteria.get(0).getValue();
            }

            System.out.println("RAW INPUT = [" + input + "]");

            // 🔥 CLEAN INPUT (IMPORTANT FIX)
            if (input != null) {
                input = input.trim();

                // Remove single quotes coming from T24
                input = input.replace("'", "").trim();
            }

            System.out.println("CLEAN INPUT = [" + input + "]");

            // 🔥 FINAL EMPTY CHECK
            if (input == null || input.isEmpty()) {
                System.out.println("EMPTY INPUT DETECTED");
                return null;   // ✅ IMPORTANT (prevents fake record)
            }

            // ✅ Data access
            DataAccess da = new DataAccess(this);

            String accId = input;

            String status = "0";
            String desc = "NOT EXIST";

            // 🔹 Check LIVE
            TStructure liveRec = null;
            try {
                liveRec = da.getRecord("ACCOUNT", accId);
            } catch (Exception e) {}

            if (liveRec != null) {
                status = "1";
                desc = "EXIST IN LIVE";
            } else {

                // 🔹 Check NAU
                TStructure nauRec = null;
                try {
                    nauRec = da.getRecord("ACCOUNT$NAU", accId);
                } catch (Exception e) {}

                if (nauRec != null) {
                    status = "2";
                    desc = "EXIST IN NAU";
                } else {

                    // 🔹 Check HIS
                    TStructure hisRec = null;
                    try {
                        hisRec = da.getRecord("ACCOUNT$HIS", accId);
                    } catch (Exception e) {}

                    if (hisRec != null) {
                        status = "3";
                        desc = "EXIST IN HIS";
                    }
                }
            }

            // ✅ FINAL OUTPUT
            List<String> result = new ArrayList<>();
            result.add(accId + "*" + status + "*" + desc);

            return result;

        } catch (Exception e) {
            e.printStackTrace();

            List<String> result = new ArrayList<>();
            result.add("ERROR**");
            return result;
        }
    }
}