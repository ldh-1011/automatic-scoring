import { PREFIX_API_AUTH } from '@/constants/url'
import request from '@/services/request'
import { DefaultResponse } from '@/types/api.common'
import { AxiosResponse } from 'axios'

export type facilityResponse = {
  id: String
  nameFacility: String
  codeFacility: String
}

export const getAllFacilityLogin = async () => {
  const res = (await request({
    url: `${PREFIX_API_AUTH}/facility-login`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<facilityResponse>>

  return res.data
}
