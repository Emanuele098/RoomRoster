export type ServicePricingType = 'PER_SOGGIORNO' | 'PER_NOTTE' | 'PER_PERSONA_PER_NOTTE';

export interface AdditionalService {
  id: number;
  name: string;
  price: number;
  pricingType: ServicePricingType;
  description: string;
}
