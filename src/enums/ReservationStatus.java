package enums;

public enum ReservationStatus{
  PENDING_ENDORSEMENT, //status when waiting for dept. head endorsement
  PENDING_OSA_APPROVAL, //" for OSA acitivity approval
  PENDING_DEAN_APPROVAL, //" for dean/principal approval
  PENDING_PPA_PROCESSING, //" when waiting for the PPA receipt and processing
  BOOKED, //venue officially reserved
  DECLINED, //request was rejected
  BLOCKED //temporarily on hold
}
