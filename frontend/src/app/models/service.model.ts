export type ServicePricingType = 'PER_STAY' | 'PER_NIGHT' | 'PER_PERSON_PER_NIGHT';

export interface AdditionalService {
  id: number;
  name: string;
  price: number;
  pricingType: ServicePricingType;
  description: string;
}
